package raystech.com.osusu_backend.controllers;

import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import raystech.com.osusu_backend.dtos.AcceptInvitationRequest;
import raystech.com.osusu_backend.dtos.GroupMemberResponse;
import raystech.com.osusu_backend.services.InvitationServiceInterface;

@RestController
@RequestMapping("/api/invitations")
public class InvitationAcceptanceController {
    private final InvitationServiceInterface invitationService;

    public InvitationAcceptanceController(InvitationServiceInterface invitationService) {
        this.invitationService = invitationService;
    }

    @PostMapping("/accept")
    public ResponseEntity<GroupMemberResponse> acceptInvitation(
            @Valid @RequestBody AcceptInvitationRequest request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(invitationService.acceptInvitation(request));
    }
}
