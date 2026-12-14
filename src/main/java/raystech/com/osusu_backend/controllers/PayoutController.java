package raystech.com.osusu_backend.controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import raystech.com.osusu_backend.dtos.PayoutResponse;
import raystech.com.osusu_backend.dtos.RecordPayoutRequest;
import raystech.com.osusu_backend.services.PayoutServiceInterface;

@RestController
@RequestMapping("/api/groups/{groupId}/periods/{periodId}/payout")
public class PayoutController {
    private final PayoutServiceInterface payoutService;

    public PayoutController(PayoutServiceInterface payoutService) {
        this.payoutService = payoutService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PayoutResponse recordPayout(@PathVariable @Positive Long groupId,
            @PathVariable @Positive Long periodId, @Valid @RequestBody RecordPayoutRequest request) {
        return payoutService.recordPayout(groupId, periodId, request);
    }

    @GetMapping
    public PayoutResponse getPayout(@PathVariable @Positive Long groupId, @PathVariable @Positive Long periodId) {
        return payoutService.getPayout(groupId, periodId);
    }
}
