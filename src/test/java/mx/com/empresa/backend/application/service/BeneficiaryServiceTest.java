package mx.com.empresa.backend.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import mx.com.empresa.backend.application.dto.request.CreateBeneficiaryRequest;
import mx.com.empresa.backend.application.dto.response.BeneficiaryResponse;
import mx.com.empresa.backend.application.port.out.BeneficiaryRepositoryPort;
import mx.com.empresa.backend.domain.exception.ActiveBeneficiaryLimitException;
import mx.com.empresa.backend.domain.exception.BeneficiaryAlreadyInactiveException;
import mx.com.empresa.backend.domain.exception.BeneficiaryNotFoundException;
import mx.com.empresa.backend.domain.exception.DuplicateClabeException;
import mx.com.empresa.backend.domain.exception.InvalidClabeException;
import mx.com.empresa.backend.domain.model.Beneficiary;
import mx.com.empresa.backend.domain.model.BeneficiaryStatus;

@ExtendWith(MockitoExtension.class)
class BeneficiaryServiceTest {

    private static final String CUSTOMER_ID = "12345678";
    private static final String CLABE = "032180000118359719";
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-11-20T10:30:00.123Z"), ZoneOffset.UTC);

    @Mock
    BeneficiaryRepositoryPort repository;

    BeneficiaryService service;

    @BeforeEach
    void setUp() {
        service = new BeneficiaryService(repository, CLOCK);
    }

    @Test
    @DisplayName("Alta exitosa, incluso cuando es el décimo beneficiario activo")
    void registersBeneficiary() {
        when(repository.existsByCustomerIdAndClabe(CUSTOMER_ID, CLABE)).thenReturn(false);
        when(repository.countActiveByCustomerId(CUSTOMER_ID)).thenReturn(9L);
        when(repository.create(any())).thenReturn(beneficiary(BeneficiaryStatus.ACTIVE));

        BeneficiaryResponse response = service.register(request(CLABE));

        assertEquals(1L, response.id());
        ArgumentCaptor<Beneficiary> saved = ArgumentCaptor.forClass(Beneficiary.class);
        verify(repository).create(saved.capture());
        assertEquals("032", saved.getValue().getBankCode());
        assertEquals(BeneficiaryStatus.ACTIVE, saved.getValue().getStatus());
        assertEquals(LocalDateTime.of(2026, 11, 20, 10, 30), saved.getValue().getCreatedAt());
    }

    @Test
    @DisplayName("Rechaza una CLABE con dígito verificador erróneo sin consultar la base de datos")
    void rejectsInvalidClabe() {
        CreateBeneficiaryRequest request = request("032180000118359710");

        assertThrows(InvalidClabeException.class, () -> service.register(request));
        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("Rechaza una CLABE ya registrada para el cliente")
    void rejectsDuplicate() {
        when(repository.existsByCustomerIdAndClabe(CUSTOMER_ID, CLABE)).thenReturn(true);
        CreateBeneficiaryRequest request = request(CLABE);

        assertThrows(DuplicateClabeException.class, () -> service.register(request));
        verify(repository, never()).create(any());
    }

    @Test
    @DisplayName("Rechaza el alta cuando el cliente ya tiene 10 activos")
    void rejectsWhenLimitReached() {
        when(repository.existsByCustomerIdAndClabe(CUSTOMER_ID, CLABE)).thenReturn(false);
        when(repository.countActiveByCustomerId(CUSTOMER_ID)).thenReturn(10L);
        CreateBeneficiaryRequest request = request(CLABE);

        assertThrows(ActiveBeneficiaryLimitException.class, () -> service.register(request));
        verify(repository, never()).create(any());
    }

    @Test
    void listsActiveBeneficiaries() {
        when(repository.findActiveByCustomerId(CUSTOMER_ID))
                .thenReturn(List.of(beneficiary(BeneficiaryStatus.ACTIVE)));

        List<BeneficiaryResponse> result = service.listActive(CUSTOMER_ID);

        assertEquals(1, result.size());
        assertEquals(CLABE, result.get(0).clabe());
    }

    @Test
    void failsWhenBeneficiaryDoesNotExist() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(BeneficiaryNotFoundException.class, () -> service.getById(99L));
        assertThrows(BeneficiaryNotFoundException.class, () -> service.deactivate(99L));
    }

    @Test
    void deactivatesBeneficiary() {
        Beneficiary beneficiary = beneficiary(BeneficiaryStatus.ACTIVE);
        when(repository.findById(1L)).thenReturn(Optional.of(beneficiary));

        BeneficiaryResponse response = service.deactivate(1L);

        assertEquals(BeneficiaryStatus.INACTIVE, response.status());
        verify(repository).updateStatus(beneficiary);
    }

    @Test
    void rejectsDeactivatingTwice() {
        when(repository.findById(1L)).thenReturn(Optional.of(beneficiary(BeneficiaryStatus.INACTIVE)));

        assertThrows(BeneficiaryAlreadyInactiveException.class, () -> service.deactivate(1L));
        verify(repository, never()).updateStatus(any());
    }

    private static CreateBeneficiaryRequest request(String clabe) {
        return new CreateBeneficiaryRequest(CUSTOMER_ID, "Proveedor papelería", "Papelería La Estrella SA de CV",
                clabe, new BigDecimal("50000.00"), "pagos@laestrella.mx");
    }

    private static Beneficiary beneficiary(BeneficiaryStatus status) {
        return Beneficiary.builder()
                .id(1L)
                .customerId(CUSTOMER_ID)
                .alias("Proveedor papelería")
                .holderName("Papelería La Estrella SA de CV")
                .clabe(CLABE)
                .bankCode("032")
                .maxAmount(new BigDecimal("50000.00"))
                .status(status)
                .createdAt(LocalDateTime.of(2026, 11, 20, 10, 30))
                .build();
    }
}
