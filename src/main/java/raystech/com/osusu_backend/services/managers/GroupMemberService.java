package raystech.com.osusu_backend.services.managers;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import raystech.com.osusu_backend.dtos.GroupMemberResponse;
import raystech.com.osusu_backend.dtos.OsusuGroupResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;
import raystech.com.osusu_backend.models.MembershipStatus;
import raystech.com.osusu_backend.repositories.GroupMemberRepository;
import raystech.com.osusu_backend.services.GroupMemberServiceInterface;
import raystech.com.osusu_backend.services.OsusuGroupServiceInterface;

@Service
@Validated
@Transactional(readOnly = true)
public class GroupMemberService implements GroupMemberServiceInterface {

    private final GroupMemberRepository memberRepository;
    private final OsusuGroupServiceInterface groupService;

    public GroupMemberService(GroupMemberRepository memberRepository,
                              OsusuGroupServiceInterface groupService) {
        this.memberRepository = memberRepository;
        this.groupService = groupService;
    }

    @Override
    public Page<GroupMemberResponse> getActiveMembers(Long groupId, int page, int size) {
        // Reuse the group service's session and ownership checks before reading members.
        groupService.getMyGroup(groupId);
        var pageable = PageRequest.of(page, size, Sort.by("joinedAt", "id"));
        return memberRepository.findByGroup_IdAndStatus(groupId, MembershipStatus.ACTIVE, pageable)
                .map(member -> new GroupMemberResponse(member.getId(), groupId,
                        member.getUser().getId(), member.getUser().getFullName(),
                        member.getStatus(), member.getJoinedAt()));
    }

    @Override
    public Page<OsusuGroupResponse> getMyJoinedGroups(int page, int size) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in");
        }
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "joinedAt", "id"));
        return memberRepository.findByUser_EmailIgnoreCaseAndStatus(
                authentication.getName(), MembershipStatus.ACTIVE, pageable).map(member -> {
                    var group = member.getGroup();
                    return new OsusuGroupResponse(group.getId(), group.getName(), group.getDescription(),
                            group.getMaster().getId(), group.getContributionAmount(), group.getCurrency(),
                            group.getFrequency(), group.getMaxMembers(), group.getStatus(), group.getCreatedAt());
                });
    }
}
