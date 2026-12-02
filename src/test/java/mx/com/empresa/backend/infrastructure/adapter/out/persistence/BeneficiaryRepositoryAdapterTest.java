package mx.com.empresa.backend.infrastructure.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;

import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;

import mx.com.empresa.backend.application.port.out.BeneficiaryRepositoryPort;
import mx.com.empresa.backend.domain.exception.DuplicateClabeException;
import mx.com.empresa.backend.domain.model.Beneficiary;
import mx.com.empresa.backend.domain.model.BeneficiaryStatus;

/** Cada prueba corre en una transacción que se revierte al terminar. */
@QuarkusTest
@TestTransaction
class BeneficiaryRepositoryAdapterTest {

    private static final String CUSTOMER_ID = "90000001";
    private static final String CLABE = "032180000118359719";

    @Inject
    BeneficiaryRepositoryPort repository;

    @Inject
    EntityManager entityManager;

    @Test
    void savesAndReadsBeneficiary() {
        Long id = repository.create(beneficiary(CUSTOMER_ID)).getId();
        entityManager.clear();

        Beneficiary found = repository.findById(id).orElseThrow();

        assertEquals(CLABE, found.getClabe());
        assertEquals("032", found.getBankCode());
        assertEquals(new BigDecimal("50000.00"), found.getMaxAmount());
        assertEquals(LocalDateTime.of(2026, 11, 20, 10, 30), found.getCreatedAt());
        assertTrue(repository.existsByCustomerIdAndClabe(CUSTOMER_ID, CLABE));
        assertFalse(repository.existsByCustomerIdAndClabe("90000002", CLABE));
    }

    @Test
    void translatesUniqueConstraintToDuplicateClabe() {
        repository.create(beneficiary(CUSTOMER_ID));
        Beneficiary duplicate = beneficiary(CUSTOMER_ID);

        assertThrows(DuplicateClabeException.class, () -> repository.create(duplicate));
    }

    @Test
    void inactiveBeneficiariesAreNotListedOrCounted() {
        Beneficiary saved = repository.create(beneficiary(CUSTOMER_ID));
        assertEquals(1, repository.countActiveByCustomerId(CUSTOMER_ID));

        saved.deactivate();
        repository.updateStatus(saved);
        entityManager.flush();
        entityManager.clear();

        assertEquals(0, repository.countActiveByCustomerId(CUSTOMER_ID));
        assertTrue(repository.findActiveByCustomerId(CUSTOMER_ID).isEmpty());
        assertEquals(BeneficiaryStatus.INACTIVE, repository.findById(saved.getId()).orElseThrow().getStatus());
    }

    private static Beneficiary beneficiary(String customerId) {
        return Beneficiary.register(customerId, "Papelería", "Papelería La Estrella", CLABE,
                new BigDecimal("50000.00"), null, LocalDateTime.of(2026, 11, 20, 10, 30));
    }
}
