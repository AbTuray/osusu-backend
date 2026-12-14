package raystech.com.osusu_backend.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.query.Param;
import raystech.com.osusu_backend.models.CycleStatus;
import raystech.com.osusu_backend.models.OsusuCycles;

import java.util.Collection;
import java.util.Optional;

public interface OsusuCycleRepository extends JpaRepository<OsusuCycles, Long> {

    long countByStatus(CycleStatus status);

    @EntityGraph(attributePaths = "group")
    @Query("select c from OsusuCycles c where exists (select m.id from CycleMembers m "
            + "where m.cycle = c and lower(m.groupMember.user.email) = lower(:email))")
    Page<OsusuCycles> findParticipatingCycles(@Param("email") String email, Pageable pageable);

    Page<OsusuCycles> findByGroup_Id(Long groupId, Pageable pageable);

    Page<OsusuCycles> findByGroup_IdAndStatus(Long groupId, CycleStatus status, Pageable pageable);

    Optional<OsusuCycles> findByIdAndGroup_Id(Long id, Long groupId);

    boolean existsByIdAndGroup_Id(Long id, Long groupId);

    boolean existsByGroup_IdAndStatusIn(Long groupId, Collection<CycleStatus> statuses);

    // Cycle creation must hold the group write lock before using this value.
    @Query("select coalesce(max(c.cycleNumber), 0) from OsusuCycles c where c.group.id = :groupId")
    Integer findHighestCycleNumber(@Param("groupId") Long groupId);
}
