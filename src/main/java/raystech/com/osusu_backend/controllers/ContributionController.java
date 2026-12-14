package raystech.com.osusu_backend.controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import raystech.com.osusu_backend.dtos.ContributionResponse;
import raystech.com.osusu_backend.dtos.RecordContributionRequest;
import raystech.com.osusu_backend.dtos.PeriodCollectionSummary;
import raystech.com.osusu_backend.dtos.CycleMemberResponse;
import raystech.com.osusu_backend.services.ContributionServiceInterface;

@RestController
@RequestMapping("/api/groups/{groupId}/periods/{periodId}/contributions")
public class ContributionController {
    private final ContributionServiceInterface contributionService;

    public ContributionController(ContributionServiceInterface contributionService) {
        this.contributionService = contributionService;
    }

    @GetMapping("/summary")
    public PeriodCollectionSummary getCollectionSummary(@PathVariable @Positive Long groupId,
                                                       @PathVariable @Positive Long periodId) {
        return contributionService.getCollectionSummary(groupId, periodId);
    }

    @GetMapping("/unpaid")
    public Page<CycleMemberResponse> getUnpaidParticipants(
            @PathVariable @Positive Long groupId, @PathVariable @Positive Long periodId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return contributionService.getUnpaidParticipants(groupId, periodId, page, size);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContributionResponse recordContribution(
            @PathVariable @Positive Long groupId,
            @PathVariable @Positive Long periodId,
            @Valid @RequestBody RecordContributionRequest request) {
        return contributionService.recordContribution(groupId, periodId, request);
    }

    @GetMapping
    public Page<ContributionResponse> getContributions(
            @PathVariable @Positive Long groupId,
            @PathVariable @Positive Long periodId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return contributionService.getContributions(groupId, periodId, page, size);
    }
}
