package raystech.com.osusu_backend.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import raystech.com.osusu_backend.models.CycleMembers;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CycleMemberRepository extends JpaRepository<CycleMembers, Long> {

    interface ParticipantCount {
        Long getCycleId();
        long getTotal();
    }

    @Query(
            "select m.cycle.id as cycleId, count(m) as total from CycleMembers m "
                    + "where m.cycle.id in :cycleIds group by m.cycle.id")
    List<ParticipantCount> countParticipantsByCycleIds(
            @Param("cycleIds") List<Long> cycleIds);

    boolean existsByCycle_IdAndGroupMember_User_EmailIgnoreCase(Long cycleId, String email);
    @EntityGraph(attributePaths = {"groupMember", "groupMember.user"})
    @Query("select m from CycleMembers m where m.cycle.id = :cycleId and not exists "
            + "(select c.id from Contributions c where c.period.id = :periodId and c.cycleMember = m) "
            + "order by m.payoutPosition asc")
    Page<CycleMembers> findUnpaidParticipants(@Param("cycleId") Long cycleId,
            @Param("periodId") Long periodId, Pageable pageable);
    Optional<CycleMembers> findByIdAndCycle_Id(Long id, Long cycleId);

    @EntityGraph(attributePaths = {"groupMember", "groupMember.group"})
    List<CycleMembers> findByCycle_IdOrderByPayoutPositionAsc(Long cycleId);

    @EntityGraph(attributePaths = {"groupMember", "groupMember.user"})
    Page<CycleMembers> findByCycle_IdOrderByPayoutPositionAsc(Long cycleId, Pageable pageable);

    long countByCycle_Id(Long cycleId);
}
