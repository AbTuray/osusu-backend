package raystech.com.osusu_backend.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import raystech.com.osusu_backend.dtos.ContributionResponse;
import raystech.com.osusu_backend.exceptions.ApiExceptionHandler;
import raystech.com.osusu_backend.models.PaymentMethod;
import raystech.com.osusu_backend.services.ContributionServiceInterface;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Standalone controller contract; security filters and the real service are not run here.
class ContributionControllerTests {
    private final ContributionServiceInterface service = mock(ContributionServiceInterface.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new ContributionController(service))
                .setControllerAdvice(new ApiExceptionHandler()).build();
    }

    @Test
    void validPaymentReturnsCreated() throws Exception {
        when(service.recordContribution(eq(5L), eq(8L), any())).thenReturn(new ContributionResponse(
                1L, 8L, 6L, 9L, "Member", new BigDecimal("100.00"), PaymentMethod.CASH,
                null, LocalDate.now(), 7L, Instant.now()));
        mvc.perform(post("/api/groups/5/periods/8/contributions")
                        .contentType(MediaType.APPLICATION_JSON).content(paymentJson("100.00", LocalDate.now())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cycleMemberId").value(6))
                .andExpect(jsonPath("$.recordedById").value(7));
    }

    @Test
    void nonPositiveAmountIsRejectedBeforeService() throws Exception {
        mvc.perform(post("/api/groups/5/periods/8/contributions")
                        .contentType(MediaType.APPLICATION_JSON).content(paymentJson("0", LocalDate.now())))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void futurePaymentDateIsRejectedBeforeService() throws Exception {
        mvc.perform(post("/api/groups/5/periods/8/contributions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(paymentJson("100.00", LocalDate.now().plusDays(1))))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void listUsesDefaultPagination() throws Exception {
        when(service.getContributions(5L, 8L, 0, 20)).thenReturn(Page.empty(PageRequest.of(0, 20)));
        mvc.perform(get("/api/groups/5/periods/8/contributions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty());
        verify(service).getContributions(5L, 8L, 0, 20);
    }

    @Test
    void invalidPageSizeIsRejected() throws Exception {
        mvc.perform(get("/api/groups/5/periods/8/contributions").param("size", "101"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    private String paymentJson(String amount, LocalDate date) {
        return "{\"cycleMemberId\":6,\"amount\":" + amount
                + ",\"paymentMethod\":\"CASH\",\"paidOn\":\"" + date + "\"}";
    }
}
