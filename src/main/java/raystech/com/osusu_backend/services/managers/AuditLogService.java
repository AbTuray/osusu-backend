package raystech.com.osusu_backend.services.managers;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import raystech.com.osusu_backend.dtos.AuditLogResponse;
import raystech.com.osusu_backend.models.*;
import raystech.com.osusu_backend.repositories.AuditLogRepository;
import raystech.com.osusu_backend.services.AuditLogServiceInterface;
import raystech.com.osusu_backend.services.OsusuGroupServiceInterface;

@Service
@Validated
public class AuditLogService implements AuditLogServiceInterface {
    private final AuditLogRepository events;
    private final OsusuGroupServiceInterface groups;

    public AuditLogService(AuditLogRepository events, OsusuGroupServiceInterface groups) {
        this.events = events;
        this.groups = groups;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void recordEvent(OsusuGroups group, Users actor, AuditAction action, Long recordId) {
        // Same transaction as the payment: both records commit or both roll back.
        events.save(new AuditLogs(group, actor, action, recordId));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLogResponse> getGroupEvents(Long groupId, int page, int size) {
        groups.getMyGroup(groupId);
        return events.findByGroup_Id(groupId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt", "id")))
                .map(event -> AuditLogResponse.from(groupId, event));
    }
}
