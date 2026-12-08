package bachelor.costmonitoring.system.Services;

import bachelor.costmonitoring.system.Calculations.MonthSummaryCalculator;
import bachelor.costmonitoring.system.DTOs.MonthSummaryDtos;
import bachelor.costmonitoring.system.Entity.*;
import bachelor.costmonitoring.system.Repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MonthSummaryService {
    private final MonthSummaryCalculator calculator;
    private final MemberRepository memberRepo;
    private final MealEntryRepository mealRepo;
    private final BazarRepository bazarRepo;
    private final UtilityItemRepository utilityRepo;
    private final UtilitySplitRepository splitRepo;
    private final MonthSummaryRepository summaryRepo;

    /** Compute live summary (no snapshot). */
    public MonthSummaryDtos.MonthSummaryDto compute(BillingMonth month) {
        UUID monthId = month.getId();
        List<Member> members = memberRepo.findByHouseIdOrderByNameAsc(month.getHouseId());

        Map<UUID, Integer> meals = new HashMap<>();
        for (MealEntry e : mealRepo.findByMonthId(monthId)) {
            // Sum up all dynamic meal types (Lunch, Dinner, Breakfast, etc.)
            int count = e.getMealCounts() != null
                    ? e.getMealCounts().values().stream().mapToInt(Integer::intValue).sum()
                    : 0;
            meals.merge(e.getMemberId(), count, Integer::sum);
        }

        Map<UUID, BigDecimal> bazar = new HashMap<>();
        for (BazarItem b : bazarRepo.findByMonthIdOrderByEntryDateDesc(monthId)) {
            bazar.merge(b.getMemberId(), b.getPrice(), BigDecimal::add);
        }

        Map<UUID, BigDecimal> utilityShare = computeUtilityShares(month, members);

        List<MonthSummaryCalculator.MemberSummaryResult> results =
                calculator.calculate(members, meals, bazar, utilityShare);

        BigDecimal totalUtility = results.stream()
                .map(MonthSummaryCalculator.MemberSummaryResult::utilityShare)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<MonthSummaryDtos.MemberSummary> dtos = results.stream().map(r -> new MonthSummaryDtos.MemberSummary(
                r.memberId(), r.memberName(), r.meals(), r.bazar(), r.mealCost(),
                r.remaining(), r.utilityShare(), r.payable())).toList();

        int totalMeals = meals.values().stream().mapToInt(Integer::intValue).sum();
        BigDecimal totalBazar = bazar.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal perMeal = totalMeals == 0 ? BigDecimal.ZERO
                : totalBazar.divide(BigDecimal.valueOf(totalMeals), 4, RoundingMode.HALF_UP);

        return new MonthSummaryDtos.MonthSummaryDto(monthId, totalMeals, totalBazar, totalUtility, perMeal, dtos);
    }

    /** Store snapshot rows for the month (used at close). */
    @Transactional
    public void snapshot(BillingMonth month) {
        MonthSummaryDtos.MonthSummaryDto computed = compute(month);
        summaryRepo.deleteByMonthId(month.getId());
        for (MonthSummaryDtos.MemberSummary m : computed.members()) {
            MonthSummary s = new MonthSummary();
            s.setMonthId(month.getId());
            s.setMemberId(m.memberId());
            s.setMeals(m.meals());
            s.setBazar(m.bazar());
            s.setMealCost(m.mealCost());
            s.setRemaining(m.remaining());
            s.setUtilityShare(m.utilityShare());
            s.setPayable(m.payable());
            s.setPerMealRate(computed.perMealRate());
            summaryRepo.save(s);
        }
    }

    public MonthSummaryDtos.MonthSummaryDto forMonth(BillingMonth month) {
        // If closed, use snapshot; otherwise compute live.
        if (month.getStatus() == MonthStatus.CLOSED) {
            List<MonthSummary> rows = summaryRepo.findByMonthId(month.getId());
            if (!rows.isEmpty()) {
                BigDecimal perMeal = rows.getFirst().getPerMealRate();
                int totalMeals = rows.stream().mapToInt(MonthSummary::getMeals).sum();
                BigDecimal totalBazar = rows.stream().map(MonthSummary::getBazar)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal totalUtility = rows.stream().map(MonthSummary::getUtilityShare)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                List<MonthSummaryDtos.MemberSummary> dtos = rows.stream().map(r -> {
                    Member mem = memberRepo.findById(r.getMemberId()).orElse(null);
                    return new MonthSummaryDtos.MemberSummary(r.getMemberId(),
                            mem != null ? mem.getName() : "?",
                            r.getMeals(), r.getBazar(), r.getMealCost(), r.getRemaining(),
                            r.getUtilityShare(), r.getPayable());
                }).toList();
                return new MonthSummaryDtos.MonthSummaryDto(month.getId(), totalMeals, totalBazar,
                        totalUtility, perMeal, dtos);
            }
        }
        return compute(month);
    }

    private Map<UUID, BigDecimal> computeUtilityShares(BillingMonth month, List<Member> members) {
        List<Member> active = members.stream().filter(Member::isActive).toList();
        int activeCount = active.size();
        Map<UUID, BigDecimal> shares = new HashMap<>();
        for (Member m : members) shares.put(m.getId(), BigDecimal.ZERO);

        for (UtilityItems u : utilityRepo.findByMonthId(month.getId())) {
            if (u.getSplitType() == SplitType.EQUAL) {
                if (activeCount == 0) continue;
                BigDecimal per = u.getAmount().divide(BigDecimal.valueOf(activeCount), 2, RoundingMode.HALF_UP);
                for (Member m : active) shares.merge(m.getId(), per, BigDecimal::add);
            } else if (u.getSplitType() == SplitType.FIXED) {
                BigDecimal per = u.getFixedPerPerson() == null ? BigDecimal.ZERO : u.getFixedPerPerson();
                for (Member m : active) shares.merge(m.getId(), per, BigDecimal::add);
            } else if (u.getSplitType() == SplitType.CUSTOM) {
                for (UtilitySplit s : splitRepo.findByUtilityItemId(u.getId())) {
                    shares.merge(s.getMemberId(), s.getAmount(), BigDecimal::add);
                }
            }
        }
        return shares;
    }
}
