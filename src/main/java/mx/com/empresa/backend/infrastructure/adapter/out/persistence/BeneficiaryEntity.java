package mx.com.empresa.backend.infrastructure.adapter.out.persistence;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import mx.com.empresa.backend.domain.model.BeneficiaryStatus;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "beneficiary", uniqueConstraints = @UniqueConstraint(
        name = BeneficiaryEntity.UNIQUE_CUSTOMER_CLABE,
        columnNames = {"customer_id", "clabe"}))
@Getter
@Setter
public class BeneficiaryEntity {

    static final String UNIQUE_CUSTOMER_CLABE = "uk_beneficiary_customer_clabe";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false, length = 8)
    private String customerId;

    @Column(nullable = false, length = 30)
    private String alias;

    @Column(name = "holder_name", nullable = false, length = 100)
    private String holderName;

    @Column(nullable = false, length = 18)
    private String clabe;

    @Column(name = "bank_code", nullable = false, length = 3)
    private String bankCode;

    @Column(name = "max_amount", nullable = false, precision = 17, scale = 2)
    private BigDecimal maxAmount;

    @Column(length = 254)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private BeneficiaryStatus status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
