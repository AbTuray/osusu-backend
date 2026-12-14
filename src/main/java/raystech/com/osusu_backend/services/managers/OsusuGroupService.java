package raystech.com.osusu_backend.services.managers;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.server.ResponseStatusException;
import raystech.com.osusu_backend.dtos.CreateOsusuGroupRequest;
import raystech.com.osusu_backend.dtos.OsusuGroupResponse;
import raystech.com.osusu_backend.dtos.UpdateGroupDetailsRequest;
import raystech.com.osusu_backend.models.OsusuGroups;
import raystech.com.osusu_backend.models.Users;
import raystech.com.osusu_backend.repositories.OsusuGroupRepository;
import raystech.com.osusu_backend.repositories.UserRepository;
import raystech.com.osusu_backend.services.OsusuGroupServiceInterface;

@Service
@Validated
@Transactional(readOnly = true)
public class OsusuGroupService implements OsusuGroupServiceInterface {

    private final OsusuGroupRepository groupRepository;
    private final UserRepository userRepository;

    public OsusuGroupService(OsusuGroupRepository groupRepository, UserRepository userRepository) {
        this.groupRepository = groupRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public OsusuGroupResponse createGroup(CreateOsusuGroupRequest request) {
        Users master = currentUser();
        OsusuGroups group = new OsusuGroups();
        group.setName(request.getName().strip());
        group.setDescription(request.getDescription() == null ? null : request.getDescription().strip());
        group.setMaster(master);
        group.setContributionAmount(request.getContributionAmount());
        group.setFrequency(request.getFrequency());
        group.setMaxMembers(request.getMaxMembers());
        return toResponse(groupRepository.save(group));
    }

    @Override
    public Page<OsusuGroupResponse> getMyGroups(int page, int size) {
        Users master = currentUser();
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt", "id"));
        return groupRepository.findByMaster_Id(master.getId(), pageable).map(this::toResponse);
    }

    @Override
    @Transactional
    public OsusuGroupResponse updateGroupDetails(Long groupId, UpdateGroupDetailsRequest request) {
        Users user = currentUser();
        // Verify ownership before locking, then recheck against the locked entity.
        groupRepository.findByIdAndMaster_Id(groupId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));
        var group = groupRepository.findByIdForUpdate(groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));
        if (!group.getMaster().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found");
        }
        group.setName(request.getName().strip());
        // PUT replaces these details; omitted description clears the existing value.
        group.setDescription(request.getDescription() == null ? null : request.getDescription().strip());
        return toResponse(group);
    }

    @Override
    public OsusuGroupResponse getMyGroup(Long groupId) {
        Users master = currentUser();
        // A missing group and another user's group both return 404.
        OsusuGroups group = groupRepository.findByIdAndMaster_Id(groupId, master.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));
        return toResponse(group);
    }

    private Users currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in");
        }
        return userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in"));
    }

    private OsusuGroupResponse toResponse(OsusuGroups group) {
        return new OsusuGroupResponse(group.getId(), group.getName(), group.getDescription(),
                group.getMaster().getId(), group.getContributionAmount(), group.getCurrency(),
                group.getFrequency(), group.getMaxMembers(), group.getStatus(), group.getCreatedAt());
    }
}
