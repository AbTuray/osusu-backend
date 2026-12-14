package raystech.com.osusu_backend.services.managers;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.server.ResponseStatusException;
import raystech.com.osusu_backend.dtos.ContributionResponse;
import raystech.com.osusu_backend.dtos.PayoutResponse;
import raystech.com.osusu_backend.dtos.OsusuCycleResponse;
import raystech.com.osusu_backend.dtos.ContributionPeriodResponse;
import raystech.com.osusu_backend.repositories.OsusuCycleRepository;
import raystech.com.osusu_backend.repositories.CycleMemberRepository;
import raystech.com.osusu_backend.repositories.ContributionPeriodRepository;
import raystech.com.osusu_backend.repositories.ContributionRepository;
import raystech.com.osusu_backend.repositories.PayoutRepository;
import raystech.com.osusu_backend.services.MemberSavingsServiceInterface;

@Service
@Validated
@Transactional(readOnly = true)
public class MemberSavingsService implements MemberSavingsServiceInterface {
    private final ContributionRepository contributions;
    private final PayoutRepository payouts;
    private final OsusuCycleRepository cycles;
    private final CycleMemberRepository participants;
    private final ContributionPeriodRepository periods;

    public MemberSavingsService(ContributionRepository contributions, PayoutRepository payouts,
            OsusuCycleRepository cycles, CycleMemberRepository participants, ContributionPeriodRepository periods) {
        this.contributions = contributions;
        this.payouts = payouts;
        this.cycles = cycles;
        this.participants = participants;
        this.periods = periods;
    }

    @Override
    public Page<OsusuCycleResponse> getMyCycles(int page, int size) {
        String email = currentEmail();
        return cycles.findParticipatingCycles(email,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt", "id")))
                .map(cycle -> new OsusuCycleResponse(cycle.getId(), cycle.getGroup().getId(),
                        cycle.getCycleNumber(), cycle.getContributionAmount(), cycle.getCurrency(), cycle.getFrequency(),
                        cycle.getStartDate(), cycle.getStatus(), participants.countByCycle_Id(cycle.getId()),
                        cycle.getCreatedAt(), cycle.getCompletedAt()));
    }

    @Override
    public Page<ContributionPeriodResponse> getMyCyclePeriods(Long cycleId, int page, int size) {
        String email = currentEmail();
        // Historical cycle participation grants access, even after a later membership change.
        if (!participants.existsByCycle_IdAndGroupMember_User_EmailIgnoreCase(cycleId, email)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cycle not found");
        }
        return periods.findByCycle_IdOrderByPeriodNumberAsc(cycleId, PageRequest.of(page, size))
                .map(period -> {
                    var user = period.getRecipient().getGroupMember().getUser();
                    return new ContributionPeriodResponse(period.getId(), cycleId, period.getPeriodNumber(),
                            user.getId(), user.getFullName(), period.getStartDate(), period.getDueDate(),
                            period.getExpectedTotal(), period.getStatus());
                });
    }

    @Override
    public Page<ContributionResponse> getMyContributions(int page, int size) {
        String email = currentEmail();
        return contributions.findByCycleMember_GroupMember_User_EmailIgnoreCase(email, historyPage(page, size))
                .map(payment -> {
                    var user = payment.getCycleMember().getGroupMember().getUser();
                    return new ContributionResponse(payment.getId(), payment.getPeriod().getId(),
                            payment.getCycleMember().getId(), user.getId(), user.getFullName(), payment.getAmount(),
                            payment.getPaymentMethod(), payment.getPaymentReference(), payment.getPaidOn(),
                            payment.getRecordedBy().getId(), payment.getRecordedAt());
                });
    }

    @Override
    public Page<PayoutResponse> getMyPayouts(int page, int size) {
        String email = currentEmail();
        return payouts.findByPeriod_Recipient_GroupMember_User_EmailIgnoreCase(email, historyPage(page, size))
                .map(payout -> {
                    var period = payout.getPeriod();
                    var user = period.getRecipient().getGroupMember().getUser();
                    return new PayoutResponse(payout.getId(), period.getId(), period.getCycle().getId(), user.getId(),
                            user.getFullName(), payout.getAmount(), period.getCycle().getCurrency(), payout.getPaymentMethod(),
                            payout.getPaymentReference(), payout.getPaidOn(), payout.getRecordedBy().getId(), payout.getRecordedAt());
                });
    }

    private PageRequest historyPage(int page, int size) {
        return PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "paidOn", "id"));
    }

    private String currentEmail() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in");
        }
        return authentication.getName();
    }
}
