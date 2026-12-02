package mx.com.empresa.backend.application.port.in;

import mx.com.empresa.backend.application.dto.request.CreateBeneficiaryRequest;
import mx.com.empresa.backend.application.dto.response.BeneficiaryResponse;

public interface RegisterBeneficiaryUseCase {

    BeneficiaryResponse register(CreateBeneficiaryRequest request);
}
