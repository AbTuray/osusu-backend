package raystech.com.osusu_backend.controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import raystech.com.osusu_backend.dtos.CreateOsusuCycleRequest;
import raystech.com.osusu_backend.dtos.CycleMemberResponse;
import raystech.com.osusu_backend.dtos.OsusuCycleResponse;
import raystech.com.osusu_backend.dtos.ContributionPeriodResponse;
import raystech.com.osusu_backend.services.OsusuCycleServiceInterface;

import java.net.URI;

@RestController
@RequestMapping("/api/groups/{groupId}/cycles")
public class OsusuCycleController {
    private final OsusuCycleServiceInterface cycleService;

    public OsusuCycleController(OsusuCycleServiceInterface cycleService) {
        this.cycleService = cycleService;
    }

    @PostMapping("/{cycleId}/start")
    public OsusuCycleResponse startCycle(@PathVariable @Positive Long groupId,
                                         @PathVariable @Positive Long cycleId) {
        return cycleService.startCycle(groupId, cycleId);
    }

    @PostMapping("/{cycleId}/cancel")
    public OsusuCycleResponse cancelDraftCycle(@PathVariable @Positive Long groupId,
                                               @PathVariable @Positive Long cycleId) {
        return cycleService.cancelDraftCycle(groupId, cycleId);
    }

    @GetMapping("/{cycleId}/periods")
    public Page<ContributionPeriodResponse> getPeriods(
            @PathVariable @Positive Long groupId, @PathVariable @Positive Long cycleId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return cycleService.getPeriods(groupId, cycleId, page, size);
    }

    @PostMapping
    public ResponseEntity<OsusuCycleResponse> createCycle(
            @PathVariable @Positive Long groupId,
            @Valid @RequestBody CreateOsusuCycleRequest request) {
        var cycle = cycleService.createCycle(groupId, request);
        return ResponseEntity.created(URI.create("/api/groups/" + groupId + "/cycles/" + cycle.id()))
                .body(cycle);
    }

    @GetMapping
    public Page<OsusuCycleResponse> getCycles(
            @PathVariable @Positive Long groupId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return cycleService.getCycles(groupId, page, size);
    }

    @GetMapping("/{cycleId}")
    public OsusuCycleResponse getCycle(@PathVariable @Positive Long groupId,
                                       @PathVariable @Positive Long cycleId) {
        return cycleService.getCycle(groupId, cycleId);
    }

    @GetMapping("/{cycleId}/members")
    public Page<CycleMemberResponse> getCycleMembers(
            @PathVariable @Positive Long groupId,
            @PathVariable @Positive Long cycleId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return cycleService.getCycleMembers(groupId, cycleId, page, size);
    }
}
