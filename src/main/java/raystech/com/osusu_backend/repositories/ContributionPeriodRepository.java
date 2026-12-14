package raystech.com.osusu_backend.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import raystech.com.osusu_backend.models.ContributionPeriods;
import java.util.Optional;
import java.time.LocalDate;
import raystech.com.osusu_backend.models.PeriodStatus;

public interface ContributionPeriodRepository extends JpaRepository<ContributionPeriods, Long> {
    @EntityGraph(attributePaths = {"recipient", "recipient.groupMember", "recipient.groupMember.user"})
    Page<ContributionPeriods> findByCycle_Group_IdAndStatusAndDueDateBefore(
            Long groupId, PeriodStatus status, LocalDate dueDate, Pageable pageable);

    long countByCycle_Id(Long cycleId);
    long countByCycle_IdAndStatus(Long cycleId, PeriodStatus status);
    boolean existsByCycle_IdAndPeriodNumberLessThanAndStatusNot(
            Long cycleId, Integer periodNumber, PeriodStatus status);
    Optional<ContributionPeriods> findByIdAndCycle_Group_Id(Long id, Long groupId);

    @EntityGraph(attributePaths = {"recipient", "recipient.groupMember", "recipient.groupMember.user"})
    Optional<ContributionPeriods> findByIdAndCycle_IdAndCycle_Group_Id(Long id, Long cycleId, Long groupId);

    boolean existsByCycle_Id(Long cycleId);

    @EntityGraph(attributePaths = {"recipient", "recipient.groupMember", "recipient.groupMember.user"})
    Page<ContributionPeriods> findByCycle_IdOrderByPeriodNumberAsc(Long cycleId, Pageable pageable);
}
