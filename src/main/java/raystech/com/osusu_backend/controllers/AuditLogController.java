package raystech.com.osusu_backend.controllers;

import jakarta.validation.constraints.*;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import raystech.com.osusu_backend.dtos.AuditLogResponse;
import raystech.com.osusu_backend.services.AuditLogServiceInterface;

@RestController
@RequestMapping("/api/groups/{groupId}/audit-logs")
public class AuditLogController {
    private final AuditLogServiceInterface auditService;

    public AuditLogController(AuditLogServiceInterface auditService) {
        this.auditService = auditService;
    }

    @GetMapping
    public Page<AuditLogResponse> getGroupEvents(@PathVariable @Positive Long groupId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return auditService.getGroupEvents(groupId, page, size);
    }
}
