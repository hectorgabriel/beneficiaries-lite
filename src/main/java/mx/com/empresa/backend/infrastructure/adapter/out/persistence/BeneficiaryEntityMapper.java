package mx.com.empresa.backend.infrastructure.adapter.out.persistence;

import mx.com.empresa.backend.domain.model.Beneficiary;

final class BeneficiaryEntityMapper {

    private BeneficiaryEntityMapper() {
    }

    static BeneficiaryEntity toEntity(Beneficiary beneficiary) {
        BeneficiaryEntity entity = new BeneficiaryEntity();
        entity.setId(beneficiary.getId());
        entity.setCustomerId(beneficiary.getCustomerId());
        entity.setAlias(beneficiary.getAlias());
        entity.setHolderName(beneficiary.getHolderName());
        entity.setClabe(beneficiary.getClabe());
        entity.setBankCode(beneficiary.getBankCode());
        entity.setMaxAmount(beneficiary.getMaxAmount());
        entity.setEmail(beneficiary.getEmail());
        entity.setStatus(beneficiary.getStatus());
        entity.setCreatedAt(beneficiary.getCreatedAt());
        return entity;
    }

    static Beneficiary toDomain(BeneficiaryEntity entity) {
        return Beneficiary.builder()
                .id(entity.getId())
                .customerId(entity.getCustomerId())
                .alias(entity.getAlias())
                .holderName(entity.getHolderName())
                .clabe(entity.getClabe())
                .bankCode(entity.getBankCode())
                .maxAmount(entity.getMaxAmount())
                .email(entity.getEmail())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
