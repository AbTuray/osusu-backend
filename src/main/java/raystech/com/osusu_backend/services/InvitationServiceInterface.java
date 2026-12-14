package raystech.com.osusu_backend.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.data.domain.Page;
import raystech.com.osusu_backend.dtos.CreateInvitationRequest;
import raystech.com.osusu_backend.dtos.CreatedInvitationResponse;
import raystech.com.osusu_backend.dtos.InvitationResponse;
import raystech.com.osusu_backend.dtos.AcceptInvitationRequest;
import raystech.com.osusu_backend.dtos.GroupMemberResponse;

public interface InvitationServiceInterface {
    GroupMemberResponse acceptInvitation(@NotNull @Valid AcceptInvitationRequest request);

    CreatedInvitationResponse createInvitation(@NotNull @Positive Long groupId,
                                               @NotNull @Valid CreateInvitationRequest request);

    Page<InvitationResponse> getInvitations(@NotNull @Positive Long groupId,
                                           @Min(0) int page, @Min(1) @Max(100) int size);

    InvitationResponse revokeInvitation(@NotNull @Positive Long groupId,
                                        @NotNull @Positive Long invitationId);
}
