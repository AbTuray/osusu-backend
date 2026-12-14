package raystech.com.osusu_backend.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "cycle_members", uniqueConstraints = {
        @UniqueConstraint(name = "uk_cycle_members_membership", columnNames = {"cycle_id", "group_member_id"}),
        @UniqueConstraint(name = "uk_cycle_members_turn", columnNames = {"cycle_id", "payout_position"})
})
@Getter
@Setter
@NoArgsConstructor
public class CycleMembers {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cycle_id", nullable = false, updatable = false)
    private OsusuCycles cycle;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_member_id", nullable = false, updatable = false)
    private GroupMembers groupMember;

    @NotNull
    @Positive
    @Column(name = "payout_position", nullable = false, updatable = false)
    private Integer payoutPosition;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Instant createdAt;

    @PrePersist
    private void onCreate() {
        createdAt = Instant.now();
    }
}
