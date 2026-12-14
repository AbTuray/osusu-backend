package raystech.com.osusu_backend.dtos;

import lombok.Getter;

// No generated toString: the one-time code must not appear in logs.
@Getter
public class CreatedInvitationResponse {
    private final InvitationResponse invitation;
    private final String code;

    public CreatedInvitationResponse(InvitationResponse invitation, String code) {
        this.invitation = invitation;
        this.code = code;
    }
}
