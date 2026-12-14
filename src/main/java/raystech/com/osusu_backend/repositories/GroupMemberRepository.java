package raystech.com.osusu_backend.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import raystech.com.osusu_backend.models.GroupMembers;
import raystech.com.osusu_backend.models.MembershipStatus;

import java.util.Optional;

public interface GroupMemberRepository extends JpaRepository<GroupMembers, Long> {

    @EntityGraph(attributePaths = "group")
    Page<GroupMembers> findByUser_Id(Long userId, Pageable pageable);

    @EntityGraph(attributePaths = {"group", "group.master"})
    Page<GroupMembers> findByUser_EmailIgnoreCaseAndStatus(
            String email, MembershipStatus status, Pageable pageable);

    Optional<GroupMembers> findByGroup_IdAndUser_Id(Long groupId, Long userId);

    boolean existsByGroup_IdAndUser_IdAndStatus(Long groupId, Long userId, MembershipStatus status);

    long countByGroup_IdAndStatus(Long groupId, MembershipStatus status);

    @EntityGraph(attributePaths = "user")
    Page<GroupMembers> findByGroup_IdAndStatus(Long groupId, MembershipStatus status, Pageable pageable);

    @EntityGraph(attributePaths = "user")
    Page<GroupMembers> findByGroup_Id(Long groupId, Pageable pageable);
}
