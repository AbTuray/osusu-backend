package raystech.com.osusu_backend.services.managers;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;
import raystech.com.osusu_backend.dtos.CreateOsusuGroupRequest;
import raystech.com.osusu_backend.models.ContributionFrequency;
import raystech.com.osusu_backend.models.GroupStatus;
import raystech.com.osusu_backend.models.OsusuGroups;
import raystech.com.osusu_backend.models.Users;
import raystech.com.osusu_backend.repositories.OsusuGroupRepository;
import raystech.com.osusu_backend.repositories.UserRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OsusuGroupServiceTests {

    private final OsusuGroupRepository groups = mock(OsusuGroupRepository.class);
    private final UserRepository users = mock(UserRepository.class);
    private final OsusuGroupService service = new OsusuGroupService(groups, users);

    @AfterEach
    void clearSession() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void unauthenticatedUserCannotReadGroups() {
        SecurityContextHolder.clearContext();
        var error = assertThrows(ResponseStatusException.class, () -> service.getMyGroup(5L));
        assertEquals(HttpStatus.UNAUTHORIZED, error.getStatusCode());
        verifyNoInteractions(groups);
    }

    @Test
    void groupLookupIsRestrictedToTheAuthenticatedOwner() {
        signIn();
        when(groups.findByIdAndMaster_Id(5L, 7L)).thenReturn(Optional.empty());
        var error = assertThrows(ResponseStatusException.class, () -> service.getMyGroup(5L));
        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
        verify(groups).findByIdAndMaster_Id(5L, 7L);
        verify(groups, never()).findById(any());
    }

    @Test
    void creationUsesTheAuthenticatedOwnerAndDraftDefaults() {
        Users owner = signIn();
        when(groups.save(any(OsusuGroups.class))).thenAnswer(invocation -> invocation.getArgument(0));
        CreateOsusuGroupRequest request = new CreateOsusuGroupRequest();
        request.setName("  Family Savings  ");
        request.setContributionAmount(new BigDecimal("100.00"));
        request.setFrequency(ContributionFrequency.WEEKLY);
        request.setMaxMembers(10);

        var response = service.createGroup(request);

        assertEquals(7L, response.masterId());
        assertEquals("Family Savings", response.name());
        assertEquals("SLE", response.currency());
        assertEquals(GroupStatus.DRAFT, response.status());
        verify(groups).save(argThat(group -> group.getMaster() == owner));
    }

    private Users signIn() {
        Users owner = mock(Users.class);
        when(owner.getId()).thenReturn(7L);
        when(users.findByEmailIgnoreCase("owner@example.com")).thenReturn(Optional.of(owner));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("owner@example.com", null, List.of()));
        return owner;
    }
}
