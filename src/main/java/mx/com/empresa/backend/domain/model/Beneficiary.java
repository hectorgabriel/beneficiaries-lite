package mx.com.empresa.backend.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import mx.com.empresa.backend.domain.exception.BeneficiaryAlreadyInactiveException;
import mx.com.empresa.backend.domain.exception.InvalidClabeException;
import mx.com.empresa.backend.domain.service.ClabeValidator;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/** Cuenta destino a la que un cliente puede hacer transferencias. */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Beneficiary {

    private static final int BANK_CODE_LENGTH = 3;

    private final Long id;
    private final String customerId;
    private final String alias;
    private final String holderName;
    private final String clabe;
    private final String bankCode;
    private final BigDecimal maxAmount;
    private final String email;
    private BeneficiaryStatus status;
    private final LocalDateTime createdAt;

    /** Crea un beneficiario nuevo: activo, sin id y con el banco obtenido de la CLABE. */
    public static Beneficiary register(String customerId, String alias, String holderName, String clabe,
            BigDecimal maxAmount, String email, LocalDateTime createdAt) {
        if (!ClabeValidator.isValid(clabe)) {
            throw new InvalidClabeException();
        }
        return Beneficiary.builder()
                .customerId(customerId)
                .alias(alias)
                .holderName(holderName)
                .clabe(clabe)
                .bankCode(clabe.substring(0, BANK_CODE_LENGTH))
                .maxAmount(maxAmount)
                .email(email)
                .status(BeneficiaryStatus.ACTIVE)
                .createdAt(createdAt)
                .build();
    }

    public void deactivate() {
        if (status == BeneficiaryStatus.INACTIVE) {
            throw new BeneficiaryAlreadyInactiveException();
        }
        status = BeneficiaryStatus.INACTIVE;
    }
}
