package mx.com.empresa.backend.infrastructure.adapter.in.rest;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import mx.com.empresa.backend.application.dto.request.CreateBeneficiaryRequest;
import mx.com.empresa.backend.application.dto.response.BeneficiaryResponse;
import mx.com.empresa.backend.application.port.in.DeactivateBeneficiaryUseCase;
import mx.com.empresa.backend.application.port.in.GetBeneficiaryUseCase;
import mx.com.empresa.backend.application.port.in.ListBeneficiariesUseCase;
import mx.com.empresa.backend.application.port.in.RegisterBeneficiaryUseCase;
import mx.com.empresa.backend.infrastructure.exception.ErrorResponse;

import lombok.RequiredArgsConstructor;

@Path("/api/v1/beneficiaries")
@Tag(name = "Beneficiarios", description = "Cuentas destino a las que un cliente puede transferir")
@Produces(MediaType.APPLICATION_JSON)
@RequiredArgsConstructor
public class BeneficiaryResource {

    private final RegisterBeneficiaryUseCase registerBeneficiary;
    private final ListBeneficiariesUseCase listBeneficiaries;
    private final GetBeneficiaryUseCase getBeneficiary;
    private final DeactivateBeneficiaryUseCase deactivateBeneficiary;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Registra un beneficiario")
    @APIResponse(responseCode = "201", description = "Beneficiario registrado",
            content = @Content(schema = @Schema(implementation = BeneficiaryResponse.class)))
    @APIResponse(responseCode = "400", description = "Datos o CLABE inválidos",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @APIResponse(responseCode = "409", description = "La CLABE ya está registrada para este cliente",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @APIResponse(responseCode = "422", description = "El cliente ya tiene 10 beneficiarios activos",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public Response register(
            @NotNull(message = "el cuerpo es obligatorio") @Valid CreateBeneficiaryRequest request,
            @Context UriInfo uriInfo) {
        BeneficiaryResponse created = registerBeneficiary.register(request);
        URI location = uriInfo.getAbsolutePathBuilder().path(created.id().toString()).build();
        return Response.created(location).entity(created).build();
    }

    @GET
    @Operation(summary = "Lista los beneficiarios activos de un cliente")
    @APIResponse(responseCode = "200", description = "Beneficiarios activos; lista vacía si no hay")
    @APIResponse(responseCode = "400", description = "customerId ausente o inválido",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public List<BeneficiaryResponse> listActive(
            @QueryParam("customerId")
            @NotNull(message = "es obligatorio")
            @Pattern(regexp = "\\d{8}", message = "debe tener exactamente 8 dígitos")
            String customerId) {
        return listBeneficiaries.listActive(customerId);
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Consulta un beneficiario por su id")
    @APIResponse(responseCode = "200", description = "Beneficiario encontrado",
            content = @Content(schema = @Schema(implementation = BeneficiaryResponse.class)))
    @APIResponse(responseCode = "404", description = "El beneficiario no existe",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public BeneficiaryResponse getById(@PathParam("id") Long id) {
        return getBeneficiary.getById(id);
    }

    @PATCH
    @Path("/{id}/deactivate")
    @Operation(summary = "Desactiva un beneficiario (baja lógica)")
    @APIResponse(responseCode = "200", description = "Beneficiario desactivado",
            content = @Content(schema = @Schema(implementation = BeneficiaryResponse.class)))
    @APIResponse(responseCode = "404", description = "El beneficiario no existe",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @APIResponse(responseCode = "409", description = "El beneficiario ya está inactivo",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public BeneficiaryResponse deactivate(@PathParam("id") Long id) {
        return deactivateBeneficiary.deactivate(id);
    }
}
