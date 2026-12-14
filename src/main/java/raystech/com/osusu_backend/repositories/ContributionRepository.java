package raystech.com.osusu_backend.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import raystech.com.osusu_backend.models.Contributions;
import java.math.BigDecimal;
import java.time.LocalDate;

public interface ContributionRepository extends JpaRepository<Contributions, Long> {
    @Query("select coalesce(sum(c.amount), 0) from Contributions c "
            + "where c.cycleMember.groupMember.user.id = :userId")
    BigDecimal sumContributionsForUser(@Param("userId") Long userId);

    @EntityGraph(attributePaths = {"period", "cycleMember", "cycleMember.groupMember", "cycleMember.groupMember.user", "recordedBy"})
    Page<Contributions> findByCycleMember_GroupMember_User_EmailIgnoreCase(String email, Pageable pageable);

    @EntityGraph(attributePaths = {"cycleMember", "cycleMember.groupMember", "cycleMember.groupMember.user"})
    Page<Contributions> findByCycleMember_GroupMember_User_Id(Long userId, Pageable pageable);

    @Query("select max(c.paidOn) from Contributions c where c.period.id = :periodId")
    LocalDate findLatestPaymentDate(@Param("periodId") Long periodId);
    interface CollectionTotals {
        long getPaidCount();
        BigDecimal getCollectedTotal();
    }

    @Query("select count(c) as paidCount, coalesce(sum(c.amount), 0) as collectedTotal "
            + "from Contributions c where c.period.id = :periodId")
    CollectionTotals getCollectionTotals(@Param("periodId") Long periodId);

    boolean existsByPeriod_IdAndCycleMember_Id(Long periodId, Long cycleMemberId);

    @EntityGraph(attributePaths = {"cycleMember", "cycleMember.groupMember", "cycleMember.groupMember.user", "recordedBy"})
    Page<Contributions> findByPeriod_Id(Long periodId, Pageable pageable);

    long countByPeriod_Id(Long periodId);

    @Query("select coalesce(sum(c.amount), 0) from Contributions c where c.period.id = :periodId")
    BigDecimal sumAmountByPeriodId(@Param("periodId") Long periodId);
}
