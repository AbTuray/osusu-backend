package raystech.com.osusu_backend.services.managers;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import raystech.com.osusu_backend.dtos.*;
import raystech.com.osusu_backend.models.*;
import raystech.com.osusu_backend.repositories.*;
import raystech.com.osusu_backend.services.InvitationServiceInterface;
import raystech.com.osusu_backend.services.OsusuGroupServiceInterface;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
@Validated
@Transactional(readOnly = true)
public class InvitationService implements InvitationServiceInterface {
    private final InvitationRepository invitations;
    private final OsusuGroupRepository groups;
    private final GroupMemberRepository members;
    private final UserRepository users;
    private final OsusuGroupServiceInterface groupService;
    private final SecureRandom random = new SecureRandom();

    public InvitationService(InvitationRepository invitations, OsusuGroupRepository groups,
                             GroupMemberRepository members, UserRepository users,
                             OsusuGroupServiceInterface groupService) {
        this.invitations = invitations;
        this.groups = groups;
        this.members = members;
        this.users = users;
        this.groupService = groupService;
    }

    @Override
    @Transactional
    public CreatedInvitationResponse createInvitation(Long groupId, CreateInvitationRequest request) {
        OsusuGroups group = ownedGroupForUpdate(groupId);
        if (group.getStatus() != GroupStatus.DRAFT) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only draft groups accept new invitations");
        }
        String phone = request.getPhoneNumber();
        if (phone.equals(group.getMaster().getPhoneNumber())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The group owner cannot invite themselves");
        }
        users.findByPhoneNumber(phone).ifPresent(user -> {
            if (members.existsByGroup_IdAndUser_IdAndStatus(groupId, user.getId(), MembershipStatus.ACTIVE)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "User is already an active member");
            }
        });
        if (members.countByGroup_IdAndStatus(groupId, MembershipStatus.ACTIVE) >= group.getMaxMembers()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Group is full");
        }
        Instant now = Instant.now();
        if (invitations.existsByGroup_IdAndPhoneNumberAndStatusAndExpiresAtAfter(
                groupId, phone, InvitationStatus.PENDING, now)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An unexpired invitation already exists");
        }
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String code = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        Invitations invitation = new Invitations();
        invitation.setGroup(group);
        invitation.setInvitedBy(group.getMaster());
        invitation.setPhoneNumber(phone);
        invitation.setCodeHash(hashCode(code));
        invitation.setExpiresAt(now.plus(Duration.ofDays(7)));
        return new CreatedInvitationResponse(toResponse(invitations.save(invitation)), code);
    }

    @Override
    public Page<InvitationResponse> getInvitations(Long groupId, int page, int size) {
        groupService.getMyGroup(groupId);
        return invitations.findByGroup_Id(groupId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt", "id")))
                .map(this::toResponse);
    }

    @Override
    @Transactional
    public InvitationResponse revokeInvitation(Long groupId, Long invitationId) {
        ownedGroupForUpdate(groupId);
        Invitations invitation = invitations.findByIdAndGroup_Id(invitationId, groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invitation not found"));
        if (invitation.getStatus() == InvitationStatus.ACCEPTED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An accepted invitation cannot be revoked");
        }
        invitation.setStatus(InvitationStatus.REVOKED);
        return toResponse(invitation);
    }

    private OsusuGroups ownedGroupForUpdate(Long groupId) {
        var owned = groupService.getMyGroup(groupId);
        OsusuGroups group = groups.findByIdForUpdate(groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));
        if (!group.getMaster().getId().equals(owned.masterId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found");
        }
        return group;
    }

    @Override
    @Transactional
    public GroupMemberResponse acceptInvitation(AcceptInvitationRequest request) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in");
        }
        Users user = users.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in"));
        String hash = hashCode(request.getCode());
        Long groupId = invitations.findGroupIdByCodeHash(hash)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invitation not found"));
        // All invitation changes acquire the group lock first. Read invitation state afterward.
        OsusuGroups group = groups.findByIdForUpdate(groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));
        Invitations invitation = invitations.findByCodeHash(hash)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invitation not found"));
        if (!invitation.getPhoneNumber().equals(user.getPhoneNumber())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invitation belongs to another phone number");
        }
        if (invitation.getStatus() != InvitationStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Invitation is no longer pending");
        }
        Instant now = Instant.now();
        if (!invitation.getExpiresAt().isAfter(now)) {
            throw new ResponseStatusException(HttpStatus.GONE, "Invitation has expired");
        }
        if (group.getStatus() != GroupStatus.DRAFT) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Group is no longer accepting members");
        }
        if (group.getMaster().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Group owner cannot accept an invitation");
        }
        if (members.findByGroup_IdAndUser_Id(groupId, user.getId()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A membership already exists for this user");
        }
        if (members.countByGroup_IdAndStatus(groupId, MembershipStatus.ACTIVE) >= group.getMaxMembers()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Group is full");
        }
        GroupMembers member = new GroupMembers();
        member.setGroup(group);
        member.setUser(user);
        GroupMembers saved = members.save(member);
        invitation.setStatus(InvitationStatus.ACCEPTED);
        invitation.setAcceptedBy(user);
        invitation.setAcceptedAt(now);
        return new GroupMemberResponse(saved.getId(), groupId, user.getId(), user.getFullName(),
                saved.getStatus(), saved.getJoinedAt());
    }

    private String hashCode(String code) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(code.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    private InvitationResponse toResponse(Invitations invitation) {
        return new InvitationResponse(invitation.getId(), invitation.getGroup().getId(),
                invitation.getPhoneNumber(), invitation.getStatus(), invitation.getExpiresAt(),
                invitation.getCreatedAt(), invitation.getAcceptedAt());
    }
}
