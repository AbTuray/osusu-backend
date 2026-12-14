package raystech.com.osusu_backend.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import raystech.com.osusu_backend.dtos.OsusuGroupResponse;
import raystech.com.osusu_backend.exceptions.ApiExceptionHandler;
import raystech.com.osusu_backend.models.ContributionFrequency;
import raystech.com.osusu_backend.models.GroupStatus;
import raystech.com.osusu_backend.services.OsusuGroupServiceInterface;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Controller contract tests; authentication is enforced by the separate security filter chain.
class OsusuGroupControllerTests {

    private final OsusuGroupServiceInterface service = mock(OsusuGroupServiceInterface.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new OsusuGroupController(service))
                .setControllerAdvice(new ApiExceptionHandler()).build();
    }

    @Test
    void validCreationReturnsCreatedAndLocation() throws Exception {
        when(service.createGroup(any())).thenReturn(new OsusuGroupResponse(
                1L, "Family Savings", null, 7L, new BigDecimal("100.00"), "SLE",
                ContributionFrequency.WEEKLY, 10, GroupStatus.DRAFT, Instant.now()));
        mvc.perform(post("/api/groups").contentType(MediaType.APPLICATION_JSON).content("""
                {"name":"Family Savings","contributionAmount":100.00,
                 "frequency":"WEEKLY","maxMembers":10}
                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/groups/1"))
                .andExpect(jsonPath("$.masterId").value(7))
                .andExpect(jsonPath("$.status").value("DRAFT"));
    }

    @Test
    void invalidFieldsAreRejectedBeforeCallingService() throws Exception {
        mvc.perform(post("/api/groups").contentType(MediaType.APPLICATION_JSON).content("""
                {"name":"","contributionAmount":0,"frequency":"WEEKLY","maxMembers":1}
                """))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void unknownFrequencyIsRejected() throws Exception {
        mvc.perform(post("/api/groups").contentType(MediaType.APPLICATION_JSON).content("""
                {"name":"Family Savings","contributionAmount":100,
                 "frequency":"YEARLY","maxMembers":10}
                """))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }
}
