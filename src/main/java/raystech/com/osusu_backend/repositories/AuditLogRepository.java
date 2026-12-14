package raystech.com.osusu_backend.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.Repository;
import raystech.com.osusu_backend.models.AuditLogs;
import raystech.com.osusu_backend.models.AuditAction;

public interface AuditLogRepository extends Repository<AuditLogs, Long> {
    AuditLogs save(AuditLogs event);

    @EntityGraph(attributePaths = "actor")
    Page<AuditLogs> findByGroup_Id(Long groupId, Pageable pageable);

    @EntityGraph(attributePaths = "actor")
    Page<AuditLogs> findByGroup_IdAndAction(Long groupId, AuditAction action, Pageable pageable);
}
