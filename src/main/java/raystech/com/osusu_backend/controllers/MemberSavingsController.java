package raystech.com.osusu_backend.controllers;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import raystech.com.osusu_backend.dtos.ContributionResponse;
import raystech.com.osusu_backend.dtos.PayoutResponse;
import raystech.com.osusu_backend.dtos.OsusuCycleResponse;
import raystech.com.osusu_backend.dtos.ContributionPeriodResponse;
import raystech.com.osusu_backend.services.MemberSavingsServiceInterface;

@RestController
@RequestMapping("/api/me")
public class MemberSavingsController {
    private final MemberSavingsServiceInterface savingsService;

    public MemberSavingsController(MemberSavingsServiceInterface savingsService) {
        this.savingsService = savingsService;
    }

    @GetMapping("/cycles")
    public Page<OsusuCycleResponse> getMyCycles(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return savingsService.getMyCycles(page, size);
    }

    @GetMapping("/cycles/{cycleId}/periods")
    public Page<ContributionPeriodResponse> getMyCyclePeriods(
            @PathVariable @Positive Long cycleId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return savingsService.getMyCyclePeriods(cycleId, page, size);
    }

    @GetMapping("/contributions")
    public Page<ContributionResponse> getMyContributions(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return savingsService.getMyContributions(page, size);
    }

    @GetMapping("/payouts")
    public Page<PayoutResponse> getMyPayouts(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return savingsService.getMyPayouts(page, size);
    }
}
