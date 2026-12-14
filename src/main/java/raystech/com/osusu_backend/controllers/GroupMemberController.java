package raystech.com.osusu_backend.controllers;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import raystech.com.osusu_backend.dtos.GroupMemberResponse;
import raystech.com.osusu_backend.services.GroupMemberServiceInterface;

@RestController
@RequestMapping("/api/groups/{groupId}/members")
public class GroupMemberController {

    private final GroupMemberServiceInterface memberService;

    public GroupMemberController(GroupMemberServiceInterface memberService) {
        this.memberService = memberService;
    }

    @GetMapping
    public Page<GroupMemberResponse> getActiveMembers(
            @PathVariable @Positive Long groupId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return memberService.getActiveMembers(groupId, page, size);
    }
}
