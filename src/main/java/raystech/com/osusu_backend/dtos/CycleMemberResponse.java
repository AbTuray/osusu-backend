package raystech.com.osusu_backend.dtos;

public record CycleMemberResponse(
        Long id,
        Long cycleId,
        Long groupMemberId,
        Long userId,
        String fullName,
        Integer payoutPosition
) {
}
