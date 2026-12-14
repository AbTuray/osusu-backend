package raystech.com.osusu_backend.controllers;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import raystech.com.osusu_backend.dtos.OsusuGroupResponse;
import raystech.com.osusu_backend.services.GroupMemberServiceInterface;

@RestController
@RequestMapping("/api/me/groups")
public class MyGroupsController {
    private final GroupMemberServiceInterface memberService;

    public MyGroupsController(GroupMemberServiceInterface memberService) {
        this.memberService = memberService;
    }

    @GetMapping
    public Page<OsusuGroupResponse> getMyJoinedGroups(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return memberService.getMyJoinedGroups(page, size);
    }
}
