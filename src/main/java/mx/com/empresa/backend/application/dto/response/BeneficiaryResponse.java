package mx.com.empresa.backend.application.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import mx.com.empresa.backend.domain.model.Beneficiary;
import mx.com.empresa.backend.domain.model.BeneficiaryStatus;

public record BeneficiaryResponse(
        Long id,
        String customerId,
        String alias,
        String holderName,
        String clabe,
        String bankCode,
        BigDecimal maxAmount,
        String email,
        BeneficiaryStatus status,
        LocalDateTime createdAt) {

    public static BeneficiaryResponse from(Beneficiary beneficiary) {
        return new BeneficiaryResponse(
                beneficiary.getId(),
                beneficiary.getCustomerId(),
                beneficiary.getAlias(),
                beneficiary.getHolderName(),
                beneficiary.getClabe(),
                beneficiary.getBankCode(),
                beneficiary.getMaxAmount(),
                beneficiary.getEmail(),
                beneficiary.getStatus(),
                beneficiary.getCreatedAt());
    }
}
