package raystech.com.osusu_backend.controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Page;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import raystech.com.osusu_backend.dtos.CreateInvitationRequest;
import raystech.com.osusu_backend.dtos.CreatedInvitationResponse;
import raystech.com.osusu_backend.dtos.InvitationResponse;
import raystech.com.osusu_backend.services.InvitationServiceInterface;

@RestController
@RequestMapping("/api/groups/{groupId}/invitations")
public class InvitationController {

    private final InvitationServiceInterface invitationService;

    public InvitationController(InvitationServiceInterface invitationService) {
        this.invitationService = invitationService;
    }

    @PostMapping
    public ResponseEntity<CreatedInvitationResponse> createInvitation(
            @PathVariable @Positive Long groupId,
            @Valid @RequestBody CreateInvitationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .cacheControl(CacheControl.noStore())
                .body(invitationService.createInvitation(groupId, request));
    }

    @GetMapping
    public Page<InvitationResponse> getInvitations(
            @PathVariable @Positive Long groupId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return invitationService.getInvitations(groupId, page, size);
    }

    @PostMapping("/{invitationId}/revoke")
    public InvitationResponse revokeInvitation(
            @PathVariable @Positive Long groupId,
            @PathVariable @Positive Long invitationId) {
        return invitationService.revokeInvitation(groupId, invitationId);
    }
}
