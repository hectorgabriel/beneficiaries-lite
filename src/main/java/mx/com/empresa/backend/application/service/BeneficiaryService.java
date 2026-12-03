package mx.com.empresa.backend.application.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import org.jboss.logging.Logger;

import mx.com.empresa.backend.application.dto.request.CreateBeneficiaryRequest;
import mx.com.empresa.backend.application.dto.response.BeneficiaryResponse;
import mx.com.empresa.backend.application.port.in.DeactivateBeneficiaryUseCase;
import mx.com.empresa.backend.application.port.in.GetBeneficiaryUseCase;
import mx.com.empresa.backend.application.port.in.ListBeneficiariesUseCase;
import mx.com.empresa.backend.application.port.in.RegisterBeneficiaryUseCase;
import mx.com.empresa.backend.application.port.out.BeneficiaryRepositoryPort;
import mx.com.empresa.backend.domain.exception.ActiveBeneficiaryLimitException;
import mx.com.empresa.backend.domain.exception.BeneficiaryNotFoundException;
import mx.com.empresa.backend.domain.exception.DuplicateClabeException;
import mx.com.empresa.backend.domain.model.Beneficiary;
import mx.com.empresa.backend.domain.service.ClabeMasker;

import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class BeneficiaryService implements RegisterBeneficiaryUseCase, ListBeneficiariesUseCase,
        GetBeneficiaryUseCase, DeactivateBeneficiaryUseCase {

    private static final Logger LOG = Logger.getLogger(BeneficiaryService.class);

    static final int MAX_ACTIVE_BENEFICIARIES = 10;

    private final BeneficiaryRepositoryPort repository;
    private final Clock clock;

    @Override
    @Transactional
    public BeneficiaryResponse register(CreateBeneficiaryRequest request) {
        Beneficiary beneficiary = Beneficiary.register(
                request.customerId(),
                request.alias(),
                request.holderName(),
                request.clabe(),
                request.maxAmount(),
                request.email(),
                LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS));

        if (repository.existsByCustomerIdAndClabe(beneficiary.getCustomerId(), beneficiary.getClabe())) {
            throw new DuplicateClabeException();
        }
        if (repository.countActiveByCustomerId(beneficiary.getCustomerId()) >= MAX_ACTIVE_BENEFICIARIES) {
            throw new ActiveBeneficiaryLimitException(MAX_ACTIVE_BENEFICIARIES);
        }

        Beneficiary created = repository.create(beneficiary);
        LOG.infof("Beneficiario registrado: id=%d, clabe=%s", created.getId(), ClabeMasker.mask(created.getClabe()));
        return BeneficiaryResponse.from(created);
    }

    @Override
    public List<BeneficiaryResponse> listActive(String customerId) {
        return repository.findActiveByCustomerId(customerId).stream()
                .map(BeneficiaryResponse::from)
                .toList();
    }

    @Override
    public BeneficiaryResponse getById(Long id) {
        return BeneficiaryResponse.from(findOrThrow(id));
    }

    @Override
    @Transactional
    public BeneficiaryResponse deactivate(Long id) {
        Beneficiary beneficiary = findOrThrow(id);
        beneficiary.deactivate();
        repository.updateStatus(beneficiary);
        LOG.infof("Beneficiario desactivado: id=%d", id);
        return BeneficiaryResponse.from(beneficiary);
    }

    private Beneficiary findOrThrow(Long id) {
        return repository.findById(id).orElseThrow(() -> new BeneficiaryNotFoundException(id));
    }
}
