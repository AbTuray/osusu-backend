package raystech.com.osusu_backend.services.managers;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import raystech.com.osusu_backend.models.GroupMembers;
import raystech.com.osusu_backend.models.MembershipStatus;
import raystech.com.osusu_backend.models.Users;
import raystech.com.osusu_backend.repositories.GroupMemberRepository;
import raystech.com.osusu_backend.services.OsusuGroupServiceInterface;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class GroupMemberServiceTests {

    private final GroupMemberRepository members = mock(GroupMemberRepository.class);
    private final OsusuGroupServiceInterface groups = mock(OsusuGroupServiceInterface.class);
    private final GroupMemberService service = new GroupMemberService(members, groups);

    @AfterEach
    void clearSession() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void joinedGroupsRequireAuthentication() {
        SecurityContextHolder.clearContext();
        var error = assertThrows(ResponseStatusException.class, () -> service.getMyJoinedGroups(0, 20));
        assertEquals(HttpStatus.UNAUTHORIZED, error.getStatusCode());
        verifyNoInteractions(members);
    }

    @Test
    void joinedGroupQueryUsesSessionIdentityAndActiveStatus() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("member@example.com", null, List.of()));
        when(members.findByUser_EmailIgnoreCaseAndStatus(
                eq("member@example.com"), eq(MembershipStatus.ACTIVE), any(Pageable.class)))
                .thenReturn(Page.empty());

        assertTrue(service.getMyJoinedGroups(0, 20).isEmpty());

        verify(members).findByUser_EmailIgnoreCaseAndStatus(
                eq("member@example.com"), eq(MembershipStatus.ACTIVE),
                argThat(page -> page.getPageNumber() == 0 && page.getPageSize() == 20));
        verifyNoInteractions(groups);
    }

    @Test
    void deniedGroupAccessPreventsReadingMembers() {
        when(groups.getMyGroup(5L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

        var error = assertThrows(ResponseStatusException.class,
                () -> service.getActiveMembers(5L, 0, 20));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
        verifyNoInteractions(members);
    }

    @Test
    void authorizedRequestReturnsActiveMembersWithPagination() {
        Users user = mock(Users.class);
        when(user.getId()).thenReturn(9L);
        when(user.getFullName()).thenReturn("Member One");
        GroupMembers member = new GroupMembers();
        member.setUser(user);
        when(members.findByGroup_IdAndStatus(eq(5L), eq(MembershipStatus.ACTIVE), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(member)));

        var result = service.getActiveMembers(5L, 0, 20);

        assertEquals(1, result.getTotalElements());
        assertEquals("Member One", result.getContent().get(0).fullName());
        assertEquals(9L, result.getContent().get(0).userId());
        var order = inOrder(groups, members);
        order.verify(groups).getMyGroup(5L);
        order.verify(members).findByGroup_IdAndStatus(eq(5L), eq(MembershipStatus.ACTIVE),
                argThat(page -> page.getPageNumber() == 0 && page.getPageSize() == 20));
    }
}
