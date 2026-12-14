package raystech.com.osusu_backend.services;

import jakarta.validation.constraints.*;
import org.springframework.data.domain.Page;
import raystech.com.osusu_backend.dtos.AuditLogResponse;
import raystech.com.osusu_backend.models.*;

public interface AuditLogServiceInterface {
    // Internal service operation; not exposed as an API endpoint.
    void recordEvent(@NotNull OsusuGroups group, @NotNull Users actor,
            @NotNull AuditAction action, @NotNull @Positive Long recordId);

    Page<AuditLogResponse> getGroupEvents(@NotNull @Positive Long groupId,
            @Min(0) int page, @Min(1) @Max(100) int size);
}
