package mx.com.empresa.backend.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import mx.com.empresa.backend.domain.exception.BeneficiaryAlreadyInactiveException;
import mx.com.empresa.backend.domain.exception.InvalidClabeException;

class BeneficiaryTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 11, 20, 10, 30);

    @Test
    void registersAsActiveWithBankCodeFromClabe() {
        Beneficiary beneficiary = register("032180000118359719");

        assertNull(beneficiary.getId());
        assertEquals("032", beneficiary.getBankCode());
        assertEquals(BeneficiaryStatus.ACTIVE, beneficiary.getStatus());
        assertEquals(NOW, beneficiary.getCreatedAt());
    }

    @Test
    void rejectsInvalidClabe() {
        assertThrows(InvalidClabeException.class, () -> register("032180000118359710"));
    }

    @Test
    void canOnlyBeDeactivatedOnce() {
        Beneficiary beneficiary = register("032180000118359719");

        beneficiary.deactivate();

        assertEquals(BeneficiaryStatus.INACTIVE, beneficiary.getStatus());
        assertThrows(BeneficiaryAlreadyInactiveException.class, beneficiary::deactivate);
    }

    private static Beneficiary register(String clabe) {
        return Beneficiary.register("12345678", "Papelería", "Papelería La Estrella", clabe,
                new BigDecimal("50000.00"), null, NOW);
    }
}
