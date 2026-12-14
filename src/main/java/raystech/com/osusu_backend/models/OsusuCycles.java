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
@Table(name = "osusu_cycles", uniqueConstraints = @UniqueConstraint(
        name = "uk_osusu_cycles_group_number", columnNames = {"group_id", "cycle_number"}))
@Getter
@Setter
@NoArgsConstructor
public class OsusuCycles {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_id", nullable = false, updatable = false)
    private OsusuGroups group;

    @NotNull
    @Positive
    @Column(name = "cycle_number", nullable = false, updatable = false)
    private Integer cycleNumber;

    // Snapshot the group's terms when the cycle is created.
    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 10, fraction = 2)
    @Column(name = "contribution_amount", nullable = false, precision = 12, scale = 2, updatable = false)
    private BigDecimal contributionAmount;

    @NotNull
    @Pattern(regexp = "SLE")
    @Column(nullable = false, length = 3, updatable = false)
    private String currency;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10, updatable = false)
    private ContributionFrequency frequency;

    @NotNull
    @Column(name = "start_date", nullable = false, updatable = false)
    private LocalDate startDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private CycleStatus status = CycleStatus.DRAFT;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Instant createdAt;

    @PrePersist
    private void onCreate() {
        createdAt = Instant.now();
    }
}
