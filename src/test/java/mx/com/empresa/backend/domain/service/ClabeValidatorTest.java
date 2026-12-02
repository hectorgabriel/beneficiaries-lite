package mx.com.empresa.backend.domain.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ClabeValidatorTest {

    @ParameterizedTest
    @DisplayName("Acepta CLABEs con dígito verificador correcto")
    @ValueSource(strings = {
            "032180000118359719",
            "000000000000000000" // S % 10 == 0: el dígito verificador es 0, no 10
    })
    void acceptsValidClabe(String clabe) {
        assertTrue(ClabeValidator.isValid(clabe));
    }

    @ParameterizedTest
    @DisplayName("Rechaza CLABEs nulas, vacías o con longitud incorrecta")
    @NullAndEmptySource
    @ValueSource(strings = {"03218000011835971", "0321800001183597190"})
    void rejectsWrongLength(String clabe) {
        assertFalse(ClabeValidator.isValid(clabe));
    }

    @ParameterizedTest
    @DisplayName("Rechaza CLABEs con caracteres no numéricos")
    @ValueSource(strings = {"03218000011835971A", "032180000 18359719", "-32180000118359719"})
    void rejectsNonNumericCharacters(String clabe) {
        assertFalse(ClabeValidator.isValid(clabe));
    }

    @Test
    @DisplayName("Rechaza cualquier otro dígito verificador")
    void rejectsWrongCheckDigit() {
        for (int digit = 0; digit <= 8; digit++) {
            assertFalse(ClabeValidator.isValid("03218000011835971" + digit));
        }
    }
}
