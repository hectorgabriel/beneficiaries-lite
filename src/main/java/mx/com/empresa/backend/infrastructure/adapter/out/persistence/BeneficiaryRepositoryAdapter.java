package mx.com.empresa.backend.infrastructure.adapter.out.persistence;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import org.hibernate.exception.ConstraintViolationException;

import mx.com.empresa.backend.application.port.out.BeneficiaryRepositoryPort;
import mx.com.empresa.backend.domain.exception.DuplicateClabeException;
import mx.com.empresa.backend.domain.model.Beneficiary;
import mx.com.empresa.backend.domain.model.BeneficiaryStatus;

import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class BeneficiaryRepositoryAdapter implements BeneficiaryRepositoryPort {

    private final EntityManager entityManager;

    @Override
    public Beneficiary create(Beneficiary beneficiary) {
        BeneficiaryEntity entity = BeneficiaryEntityMapper.toEntity(beneficiary);
        try {
            entityManager.persist(entity);
            // Fuerza el INSERT aquí para detectar un duplicado creado por otra petición simultánea.
            entityManager.flush();
        } catch (ConstraintViolationException e) {
            if (isDuplicateClabe(e)) {
                throw new DuplicateClabeException();
            }
            throw e;
        }
        return BeneficiaryEntityMapper.toDomain(entity);
    }

    @Override
    public void updateStatus(Beneficiary beneficiary) {
        // La entidad queda administrada: Hibernate genera el UPDATE al confirmar la transacción.
        entityManager.find(BeneficiaryEntity.class, beneficiary.getId()).setStatus(beneficiary.getStatus());
    }

    @Override
    public Optional<Beneficiary> findById(Long id) {
        return Optional.ofNullable(entityManager.find(BeneficiaryEntity.class, id))
                .map(BeneficiaryEntityMapper::toDomain);
    }

    @Override
    public List<Beneficiary> findActiveByCustomerId(String customerId) {
        return entityManager.createQuery("""
                        select b from BeneficiaryEntity b
                        where b.customerId = :customerId and b.status = :status
                        order by b.id
                        """, BeneficiaryEntity.class)
                .setParameter("customerId", customerId)
                .setParameter("status", BeneficiaryStatus.ACTIVE)
                .getResultStream()
                .map(BeneficiaryEntityMapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByCustomerIdAndClabe(String customerId, String clabe) {
        return entityManager.createQuery("""
                        select count(b) from BeneficiaryEntity b
                        where b.customerId = :customerId and b.clabe = :clabe
                        """, Long.class)
                .setParameter("customerId", customerId)
                .setParameter("clabe", clabe)
                .getSingleResult() > 0;
    }

    @Override
    public long countActiveByCustomerId(String customerId) {
        return entityManager.createQuery("""
                        select count(b) from BeneficiaryEntity b
                        where b.customerId = :customerId and b.status = :status
                        """, Long.class)
                .setParameter("customerId", customerId)
                .setParameter("status", BeneficiaryStatus.ACTIVE)
                .getSingleResult();
    }

    private static boolean isDuplicateClabe(ConstraintViolationException e) {
        String constraint = e.getConstraintName();
        return constraint != null
                && constraint.toLowerCase(Locale.ROOT).contains(BeneficiaryEntity.UNIQUE_CUSTOMER_CLABE);
    }
}
