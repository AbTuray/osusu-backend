package raystech.com.osusu_backend.dtos;

import raystech.com.osusu_backend.models.AuditAction;
import raystech.com.osusu_backend.models.AuditLogs;
import java.time.Instant;

public record AuditLogResponse(Long id, Long groupId, Long actorId, String actorName,
        AuditAction action, Long recordId, Instant createdAt) {
    public static AuditLogResponse from(Long groupId, AuditLogs event) {
        var actor = event.getActor();
        return new AuditLogResponse(event.getId(), groupId, actor.getId(), actor.getFullName(),
                event.getAction(), event.getRecordId(), event.getCreatedAt());
    }
}
