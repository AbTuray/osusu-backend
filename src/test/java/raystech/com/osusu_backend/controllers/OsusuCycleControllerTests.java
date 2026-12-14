package raystech.com.osusu_backend.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import raystech.com.osusu_backend.dtos.OsusuCycleResponse;
import raystech.com.osusu_backend.exceptions.ApiExceptionHandler;
import raystech.com.osusu_backend.models.ContributionFrequency;
import raystech.com.osusu_backend.models.CycleStatus;
import raystech.com.osusu_backend.services.OsusuCycleServiceInterface;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Standalone controller tests do not exercise session security or the real service.
class OsusuCycleControllerTests {
    private final OsusuCycleServiceInterface service = mock(OsusuCycleServiceInterface.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new OsusuCycleController(service))
                .setControllerAdvice(new ApiExceptionHandler()).build();
    }

    @Test
    void validCreationReturnsCreatedAndCycleLocation() throws Exception {
        LocalDate date = LocalDate.now().plusDays(1);
        when(service.createCycle(eq(5L), any())).thenReturn(new OsusuCycleResponse(
                3L, 5L, 1, new BigDecimal("100.00"), "SLE", ContributionFrequency.WEEKLY,
                date, CycleStatus.DRAFT, 2, null, null));
        mvc.perform(post("/api/groups/5/cycles").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"startDate\":\"" + date + "\",\"memberIdsInPayoutOrder\":[4,2]}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/groups/5/cycles/3"))
                .andExpect(jsonPath("$.participantCount").value(2));
    }

    @Test
    void duplicateParticipantsAreRejectedBeforeCallingService() throws Exception {
        mvc.perform(post("/api/groups/5/cycles").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"startDate\":\"" + LocalDate.now().plusDays(1)
                                + "\",\"memberIdsInPayoutOrder\":[4,4]}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void participantEndpointPassesBothIdsAndDefaultPagination() throws Exception {
        when(service.getCycleMembers(5L, 3L, 0, 20)).thenReturn(Page.empty(PageRequest.of(0, 20)));
        mvc.perform(get("/api/groups/5/cycles/3/members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty());
        verify(service).getCycleMembers(5L, 3L, 0, 20);
    }

    @Test
    void negativePageIsRejected() throws Exception {
        mvc.perform(get("/api/groups/5/cycles").param("page", "-1"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }
}
