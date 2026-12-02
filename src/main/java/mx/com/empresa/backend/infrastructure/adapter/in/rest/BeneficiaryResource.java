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

import mx.com.empresa.backend.application.dto.request.CreateBeneficiaryRequest;
import mx.com.empresa.backend.application.dto.response.BeneficiaryResponse;
import mx.com.empresa.backend.application.port.in.DeactivateBeneficiaryUseCase;
import mx.com.empresa.backend.application.port.in.GetBeneficiaryUseCase;
import mx.com.empresa.backend.application.port.in.ListBeneficiariesUseCase;
import mx.com.empresa.backend.application.port.in.RegisterBeneficiaryUseCase;

import lombok.RequiredArgsConstructor;

@Path("/api/v1/beneficiaries")
@Produces(MediaType.APPLICATION_JSON)
@RequiredArgsConstructor
public class BeneficiaryResource {

    private final RegisterBeneficiaryUseCase registerBeneficiary;
    private final ListBeneficiariesUseCase listBeneficiaries;
    private final GetBeneficiaryUseCase getBeneficiary;
    private final DeactivateBeneficiaryUseCase deactivateBeneficiary;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response register(
            @NotNull(message = "el cuerpo es obligatorio") @Valid CreateBeneficiaryRequest request,
            @Context UriInfo uriInfo) {
        BeneficiaryResponse created = registerBeneficiary.register(request);
        URI location = uriInfo.getAbsolutePathBuilder().path(created.id().toString()).build();
        return Response.created(location).entity(created).build();
    }

    @GET
    public List<BeneficiaryResponse> listActive(
            @QueryParam("customerId")
            @NotNull(message = "es obligatorio")
            @Pattern(regexp = "\\d{8}", message = "debe tener exactamente 8 dígitos")
            String customerId) {
        return listBeneficiaries.listActive(customerId);
    }

    @GET
    @Path("/{id}")
    public BeneficiaryResponse getById(@PathParam("id") Long id) {
        return getBeneficiary.getById(id);
    }

    @PATCH
    @Path("/{id}/deactivate")
    public BeneficiaryResponse deactivate(@PathParam("id") Long id) {
        return deactivateBeneficiary.deactivate(id);
    }
}
