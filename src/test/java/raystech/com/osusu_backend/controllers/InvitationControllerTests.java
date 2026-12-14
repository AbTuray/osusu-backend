package raystech.com.osusu_backend.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import raystech.com.osusu_backend.dtos.CreatedInvitationResponse;
import raystech.com.osusu_backend.dtos.InvitationResponse;
import raystech.com.osusu_backend.exceptions.ApiExceptionHandler;
import raystech.com.osusu_backend.models.InvitationStatus;
import raystech.com.osusu_backend.services.InvitationServiceInterface;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Controller contract only: this standalone setup does not run security filters or the real service.
class InvitationControllerTests {
    private final InvitationServiceInterface service = mock(InvitationServiceInterface.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new InvitationController(service))
                .setControllerAdvice(new ApiExceptionHandler()).build();
    }

    @Test
    void creationReturnsOneTimeCodeWithNoStoreHeader() throws Exception {
        var invitation = new InvitationResponse(1L, 5L, "+23278123456",
                InvitationStatus.PENDING, Instant.now().plusSeconds(3600), Instant.now(), null);
        when(service.createInvitation(eq(5L), any()))
                .thenReturn(new CreatedInvitationResponse(invitation, "test-code"));
        mvc.perform(post("/api/groups/5/invitations").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"phoneNumber\":\"+23278123456\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.code").value("test-code"))
                .andExpect(jsonPath("$.invitation.id").value(1));
    }

    @Test
    void invalidPhoneNumberIsRejected() throws Exception {
        mvc.perform(post("/api/groups/5/invitations").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"phoneNumber\":\"abc\"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void listingUsesDefaultPagination() throws Exception {
        when(service.getInvitations(5L, 0, 20)).thenReturn(Page.empty(PageRequest.of(0, 20)));
        mvc.perform(get("/api/groups/5/invitations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty());
        verify(service).getInvitations(5L, 0, 20);
    }

    @Test
    void revokeUsesBothGroupAndInvitationIds() throws Exception {
        when(service.revokeInvitation(5L, 1L)).thenReturn(new InvitationResponse(
                1L, 5L, "+23278123456", InvitationStatus.REVOKED,
                Instant.now().plusSeconds(3600), Instant.now(), null));
        mvc.perform(post("/api/groups/5/invitations/1/revoke"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REVOKED"));
        verify(service).revokeInvitation(5L, 1L);
    }
}
