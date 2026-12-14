package raystech.com.osusu_backend.dtos;

import java.time.Instant;

public record UserResponse(
        Long id,
        String fullName,
        String phoneNumber,
        String email,
        Instant createdAt
) {
}
