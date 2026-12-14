package raystech.com.osusu_backend.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "payouts")
@Getter
@Setter
@NoArgsConstructor
public class Payouts {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "period_id", nullable = false, unique = true, updatable = false)
    private ContributionPeriods period;

    @NotNull
    @DecimalMin("0.01")
    @Column(nullable = false, precision = 22, scale = 2, updatable = false)
    private BigDecimal amount;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 20, updatable = false)
    private PaymentMethod paymentMethod;

    @Size(max = 100)
    @Column(name = "payment_reference", length = 100, updatable = false)
    private String paymentReference;

    @NotNull
    @PastOrPresent
    @Column(name = "paid_on", nullable = false, updatable = false)
    private LocalDate paidOn;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recorded_by", nullable = false, updatable = false)
    private Users recordedBy;

    @Column(name = "recorded_at", nullable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Instant recordedAt;

    @PrePersist
    private void onRecord() {
        recordedAt = Instant.now();
    }
}
