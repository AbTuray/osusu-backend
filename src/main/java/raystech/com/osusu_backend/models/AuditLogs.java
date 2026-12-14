package raystech.com.osusu_backend.models;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;
import java.time.Instant;

@Entity
@Immutable
@Table(name = "audit_logs", indexes = @Index(name = "idx_audit_group_time", columnList = "group_id,created_at"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AuditLogs {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_id", nullable = false, updatable = false)
    private OsusuGroups group;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "actor_id", nullable = false, updatable = false)
    private Users actor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30, updatable = false)
    private AuditAction action;

    @Column(name = "record_id", nullable = false, updatable = false)
    private Long recordId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public AuditLogs(OsusuGroups group, Users actor, AuditAction action, Long recordId) {
        this.group = group;
        this.actor = actor;
        this.action = action;
        this.recordId = recordId;
    }

    @PrePersist
    private void onCreate() {
        createdAt = Instant.now();
    }
}
