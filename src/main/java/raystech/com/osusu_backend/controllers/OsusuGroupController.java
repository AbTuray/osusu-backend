package raystech.com.osusu_backend.controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import raystech.com.osusu_backend.dtos.CreateOsusuGroupRequest;
import raystech.com.osusu_backend.dtos.OsusuGroupResponse;
import raystech.com.osusu_backend.dtos.UpdateGroupDetailsRequest;
import raystech.com.osusu_backend.services.OsusuGroupServiceInterface;

import java.net.URI;

@RestController
@RequestMapping("/api/groups")
public class OsusuGroupController {

    private final OsusuGroupServiceInterface groupService;

    public OsusuGroupController(OsusuGroupServiceInterface groupService) {
        this.groupService = groupService;
    }

    @PutMapping("/{groupId}/details")
    public OsusuGroupResponse updateGroupDetails(@PathVariable @Positive Long groupId,
            @Valid @RequestBody UpdateGroupDetailsRequest request) {
        return groupService.updateGroupDetails(groupId, request);
    }

    @PostMapping
    public ResponseEntity<OsusuGroupResponse> createGroup(
            @Valid @RequestBody CreateOsusuGroupRequest request) {
        OsusuGroupResponse group = groupService.createGroup(request);
        return ResponseEntity.created(URI.create("/api/groups/" + group.id())).body(group);
    }

    @GetMapping
    public Page<OsusuGroupResponse> getMyGroups(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return groupService.getMyGroups(page, size);
    }

    @GetMapping("/{groupId}")
    public OsusuGroupResponse getMyGroup(@PathVariable @Positive Long groupId) {
        return groupService.getMyGroup(groupId);
    }
}
