package raystech.com.osusu_backend.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "contribution_periods", uniqueConstraints = {
        @UniqueConstraint(name = "uk_period_cycle_number", columnNames = {"cycle_id", "period_number"}),
        @UniqueConstraint(name = "uk_period_recipient", columnNames = {"recipient_id"})
})
@Getter
@Setter
@NoArgsConstructor
public class ContributionPeriods {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cycle_id", nullable = false, updatable = false)
    private OsusuCycles cycle;

    @NotNull
    @Positive
    @Column(name = "period_number", nullable = false, updatable = false)
    private Integer periodNumber;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipient_id", nullable = false, updatable = false)
    private CycleMembers recipient;

    @NotNull
    @Column(name = "start_date", nullable = false, updatable = false)
    private LocalDate startDate;

    @NotNull
    @Column(name = "due_date", nullable = false, updatable = false)
    private LocalDate dueDate;

    @NotNull
    @DecimalMin("0.01")
    @Column(name = "expected_total", nullable = false, precision = 22, scale = 2, updatable = false)
    private BigDecimal expectedTotal;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private PeriodStatus status = PeriodStatus.PENDING;
}
