package raystech.com.osusu_backend.services.managers;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;
import raystech.com.osusu_backend.dtos.AcceptInvitationRequest;
import raystech.com.osusu_backend.models.*;
import raystech.com.osusu_backend.repositories.*;
import raystech.com.osusu_backend.services.OsusuGroupServiceInterface;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class InvitationAcceptanceTests {
    private final InvitationRepository invitations = mock(InvitationRepository.class);
    private final OsusuGroupRepository groups = mock(OsusuGroupRepository.class);
    private final GroupMemberRepository members = mock(GroupMemberRepository.class);
    private final UserRepository users = mock(UserRepository.class);
    private final InvitationService service = new InvitationService(invitations, groups, members, users,
            mock(OsusuGroupServiceInterface.class));
    private final Invitations invitation = new Invitations();
    private final OsusuGroups group = new OsusuGroups();
    private final AcceptInvitationRequest request = new AcceptInvitationRequest();

    @BeforeEach
    void setUp() {
        Users user = mock(Users.class);
        when(user.getId()).thenReturn(9L);
        when(user.getPhoneNumber()).thenReturn("+23278123456");
        Users master = mock(Users.class);
        when(master.getId()).thenReturn(7L);
        group.setMaster(master);
        group.setMaxMembers(10);
        invitation.setGroup(group);
        invitation.setPhoneNumber("+23278123456");
        invitation.setExpiresAt(Instant.now().plusSeconds(3600));
        request.setCode("A".repeat(43));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("member@example.com", null, List.of()));
        when(users.findByEmailIgnoreCase("member@example.com")).thenReturn(Optional.of(user));
        when(invitations.findGroupIdByCodeHash(anyString())).thenReturn(Optional.of(5L));
        when(groups.findByIdForUpdate(5L)).thenReturn(Optional.of(group));
        when(invitations.findByCodeHash(anyString())).thenReturn(Optional.of(invitation));
        when(members.save(any(GroupMembers.class))).thenAnswer(call -> call.getArgument(0));
    }

    @AfterEach
    void clearSession() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void validInvitationCreatesMembershipAndConsumesInvitation() {
        var result = service.acceptInvitation(request);
        assertEquals(9L, result.userId());
        assertEquals(MembershipStatus.ACTIVE, result.status());
        assertEquals(InvitationStatus.ACCEPTED, invitation.getStatus());
        assertNotNull(invitation.getAcceptedAt());
        var order = inOrder(groups, invitations);
        order.verify(invitations).findGroupIdByCodeHash(anyString());
        order.verify(groups).findByIdForUpdate(5L);
        order.verify(invitations).findByCodeHash(anyString());
    }

    @Test
    void wrongPhoneCannotJoin() {
        invitation.setPhoneNumber("+23277111111");
        assertRejected(HttpStatus.FORBIDDEN);
    }

    @Test
    void expiredInvitationCannotJoin() {
        invitation.setExpiresAt(Instant.now().minusSeconds(1));
        assertRejected(HttpStatus.GONE);
    }

    @Test
    void revokedInvitationCannotJoin() {
        invitation.setStatus(InvitationStatus.REVOKED);
        assertRejected(HttpStatus.CONFLICT);
    }

    @Test
    void fullGroupCannotBeOverfilled() {
        when(members.countByGroup_IdAndStatus(5L, MembershipStatus.ACTIVE)).thenReturn(10L);
        assertRejected(HttpStatus.CONFLICT);
    }

    private void assertRejected(HttpStatus expected) {
        var error = assertThrows(ResponseStatusException.class, () -> service.acceptInvitation(request));
        assertEquals(expected, error.getStatusCode());
        verify(members, never()).save(any());
        assertNull(invitation.getAcceptedAt());
    }
}
