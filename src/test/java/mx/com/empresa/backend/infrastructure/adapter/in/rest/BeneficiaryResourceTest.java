package mx.com.empresa.backend.infrastructure.adapter.in.rest;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.notNullValue;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;

/** Las pruebas comparten la base de datos, así que cada una usa su propio customerId. */
@QuarkusTest
class BeneficiaryResourceTest {

    private static final String PATH = "/api/v1/beneficiaries";
    private static final String CLABE = "032180000118359719";
    private static final String TIMESTAMP = "\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}";

    /** CLABEs válidas y distintas entre sí. */
    private static final String[] VALID_CLABES = {
            "002180000000000012", "002180000000000025", "002180000000000038", "002180000000000041",
            "002180000000000054", "002180000000000067", "002180000000000070", "002180000000000083",
            "002180000000000096", "002180000000000106", "002180000000000119"
    };

    @Test
    @DisplayName("POST exitoso responde 201 con el beneficiario y su ubicación")
    void createsBeneficiary() {
        ValidatableResponse response = post(body("10000001", CLABE))
                .statusCode(201)
                .body("id", notNullValue())
                .body("customerId", equalTo("10000001"))
                .body("clabe", equalTo(CLABE))
                .body("bankCode", equalTo("032"))
                .body("maxAmount", equalTo(50000.00f))
                .body("status", equalTo("ACTIVE"))
                .body("createdAt", matchesPattern(TIMESTAMP));

        int id = response.extract().path("id");
        response.header("Location", endsWith(PATH + "/" + id));
        given().get(PATH + "/" + id).then().statusCode(200).body("id", equalTo(id));
    }

    @Test
    @DisplayName("El email es opcional")
    void createsBeneficiaryWithoutEmail() {
        Map<String, Object> body = body("10000002", CLABE);
        body.remove("email");

        post(body).statusCode(201);
    }

    @Test
    @DisplayName("POST con body inválido responde 400 y lista los campos en details")
    void rejectsInvalidBody() {
        assertError(post(Map.of("customerId", "123", "alias", "ab", "clabe", "12", "maxAmount", 0, "email", "x")), 400)
                .body("message", equalTo("Datos de entrada inválidos"))
                .body("details.field", contains("alias", "clabe", "customerId", "email", "holderName", "maxAmount"))
                .body("details.message", hasItems("es obligatorio", "debe ser mayor a 0"));
    }

    @Test
    void rejectsMoreThanTwoDecimals() {
        Map<String, Object> body = body("10000003", CLABE);
        body.put("maxAmount", 10.123);

        assertError(post(body), 400).body("details.field", contains("maxAmount"));
    }

    @Test
    void rejectsWrongCheckDigit() {
        assertError(post(body("10000004", "032180000118359710")), 400)
                .body("message", equalTo("CLABE inválida"))
                .body("details", empty());
    }

    @Test
    @DisplayName("JSON mal formado o con tipos incorrectos usa el formato estándar")
    void rejectsUnreadableJson() {
        assertError(given().contentType(ContentType.JSON).body("{\"customerId\":").post(PATH).then(), 400);

        Map<String, Object> body = body("10000005", CLABE);
        body.put("maxAmount", "abc");
        assertError(post(body), 400).body("details.field", contains("maxAmount"));
    }

    @Test
    @DisplayName("La misma CLABE se rechaza para el mismo cliente, pero no para otro")
    void rejectsDuplicateClabeForSameCustomer() {
        post(body("10000006", CLABE)).statusCode(201);

        assertError(post(body("10000006", CLABE)), 409)
                .body("message", equalTo("La CLABE ya está registrada para este cliente"));
        post(body("10000007", CLABE)).statusCode(201);
    }

    @Test
    @DisplayName("El beneficiario activo número 11 se rechaza; al desactivar uno se libera el lugar")
    void limitsActiveBeneficiaries() {
        String customerId = "10000008";
        int firstId = post(body(customerId, VALID_CLABES[0])).statusCode(201).extract().path("id");
        for (int i = 1; i < 10; i++) {
            post(body(customerId, VALID_CLABES[i])).statusCode(201);
        }

        assertError(post(body(customerId, VALID_CLABES[10])), 422);

        given().patch(PATH + "/" + firstId + "/deactivate").then().statusCode(200);
        post(body(customerId, VALID_CLABES[10])).statusCode(201);
    }

    @Test
    void returns404WhenBeneficiaryDoesNotExist() {
        assertError(given().get(PATH + "/999999").then(), 404);
        assertError(given().patch(PATH + "/999999/deactivate").then(), 404);
    }

    @Test
    void unknownRouteUsesStandardError() {
        assertError(given().get("/no-existe").then(), 404);
    }

    @Test
    @DisplayName("Desactivar dos veces responde 409 y el beneficiario deja de listarse")
    void deactivatesOnlyOnce() {
        String customerId = "10000009";
        int inactiveId = post(body(customerId, VALID_CLABES[0])).extract().path("id");
        int activeId = post(body(customerId, VALID_CLABES[1])).extract().path("id");

        given().patch(PATH + "/" + inactiveId + "/deactivate").then()
                .statusCode(200)
                .body("status", equalTo("INACTIVE"));

        assertError(given().patch(PATH + "/" + inactiveId + "/deactivate").then(), 409);
        given().queryParam("customerId", customerId).get(PATH).then()
                .statusCode(200)
                .body("id", contains(activeId));
        given().get(PATH + "/" + inactiveId).then().statusCode(200).body("status", equalTo("INACTIVE"));
    }

    @Test
    void listRequiresValidCustomerId() {
        assertError(given().get(PATH).then(), 400).body("details.field", contains("customerId"));
        assertError(given().queryParam("customerId", "abc").get(PATH).then(), 400);
        given().queryParam("customerId", "99999999").get(PATH).then().statusCode(200).body("", hasSize(0));
    }

    private static ValidatableResponse post(Map<String, Object> body) {
        return given().contentType(ContentType.JSON).body(body).post(PATH).then();
    }

    private static ValidatableResponse assertError(ValidatableResponse response, int status) {
        return response
                .statusCode(status)
                .contentType(ContentType.JSON)
                .body("code", equalTo("BEN-" + status))
                .body("message", notNullValue())
                .body("timestamp", matchesPattern(TIMESTAMP))
                .body("details", notNullValue());
    }

    private static Map<String, Object> body(String customerId, String clabe) {
        Map<String, Object> body = new HashMap<>();
        body.put("customerId", customerId);
        body.put("alias", "Proveedor papelería");
        body.put("holderName", "Papelería La Estrella SA de CV");
        body.put("clabe", clabe);
        body.put("maxAmount", 50000.00);
        body.put("email", "pagos@laestrella.mx");
        return body;
    }
}
