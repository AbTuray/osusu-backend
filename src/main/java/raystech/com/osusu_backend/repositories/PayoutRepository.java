package raystech.com.osusu_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import raystech.com.osusu_backend.models.Payouts;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface PayoutRepository extends JpaRepository<Payouts, Long> {
    @Query("select coalesce(sum(p.amount), 0) from Payouts p "
            + "where p.period.recipient.groupMember.user.id = :userId")
    BigDecimal sumPayoutsForRecipient(@Param("userId") Long userId);

    @EntityGraph(attributePaths = {"period", "period.cycle", "period.recipient",
            "period.recipient.groupMember", "period.recipient.groupMember.user", "recordedBy"})
    Page<Payouts> findByPeriod_Recipient_GroupMember_User_EmailIgnoreCase(String email, Pageable pageable);

    @EntityGraph(attributePaths = {"period", "period.cycle", "period.recipient",
            "period.recipient.groupMember", "period.recipient.groupMember.user", "recordedBy"})
    Page<Payouts> findByPeriod_Recipient_GroupMember_User_Id(Long userId, Pageable pageable);

    boolean existsByPeriod_Id(Long periodId);
    Optional<Payouts> findByPeriod_Id(Long periodId);

    Optional<Payouts> findByPeriod_IdAndPeriod_Cycle_Group_Id(Long periodId, Long groupId);
}
