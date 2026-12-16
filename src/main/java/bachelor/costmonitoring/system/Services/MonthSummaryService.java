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
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MonthSummaryService {
    private final MonthSummaryCalculator calculator;
    private final MemberRepository memberRepo;
    private final MealEntryRepository mealRepo;
    private final MealTypeRepository mealTypeRepo;
    private final BazarRepository bazarRepo;
    private final UtilityItemRepository utilityRepo;
    private final UtilitySplitRepository splitRepo;
    private final MonthSummaryRepository summaryRepo;

    /** Compute live summary (no snapshot). */
    public MonthSummaryDtos.MonthSummaryDto compute(BillingMonth month) {
        UUID monthId = month.getId();
        List<Member> members = memberRepo.findByHouseIdOrderByNameAsc(month.getHouseId());

        List<MealType> allTypes = mealTypeRepo.findByHouseIdOrderBySortOrderAsc(month.getHouseId());
        Map<UUID, MealType> typeById = allTypes.stream()
                .collect(Collectors.toMap(MealType::getId, t -> t));

        LocalDate today = LocalDate.now();

        Map<UUID, Integer> meals = new HashMap<>();
        for (MealEntry e : mealRepo.findByMonthId(monthId)) {
            if (e.getEntryDate().isAfter(today)) continue;

            int count = 0;
            if (e.getMealCounts() != null) {
                for (Map.Entry<String, Integer> entry : e.getMealCounts().entrySet()) {
                    UUID typeId;
                    try {
                        typeId = UUID.fromString(entry.getKey());
                    } catch (IllegalArgumentException ex) {
                        continue;
                    }
                    MealType type = typeById.get(typeId);
                    if (type == null) continue;

                    LocalDate entryDate = e.getEntryDate();
                    LocalDate created = type.getCreatedDate() != null
                            ? type.getCreatedDate()
                            : (type.getCreatedAt() != null
                            ? type.getCreatedAt().atZone(java.time.ZoneId.of("Asia/Dhaka")).toLocalDate()
                            : null);
                    LocalDate deleted = type.getDeletedAt();

                    if (created != null && created.isAfter(entryDate)) continue;
                    if (deleted != null && !entryDate.isBefore(deleted)) continue;

                    count += entry.getValue() != null ? entry.getValue() : 0;
                }
            }
            meals.merge(e.getMemberId(), count, Integer::sum);
        }

        Map<UUID, BigDecimal> bazar = new HashMap<>();
        for (BazarItem b : bazarRepo.findByMonthIdOrderByEntryDateDesc(monthId)) {
            bazar.merge(b.getMemberId(), b.getPrice(), BigDecimal::add);
        }

        Map<UUID, BigDecimal> utilityShare = computeUtilityShares(month, members);

        List<Member> active = members.stream().filter(Member::isActive).toList();
        int activeCount = active.size();

        BigDecimal houseRent = month.getHouseRent() != null ? month.getHouseRent() : BigDecimal.ZERO;
        BigDecimal rentPerPerson = activeCount == 0
                ? BigDecimal.ZERO
                : houseRent.divide(BigDecimal.valueOf(activeCount), 2, RoundingMode.HALF_UP);

        Map<UUID, BigDecimal> rentShare = new HashMap<>();
        for (Member m : members) {
            rentShare.put(m.getId(), m.isActive() ? rentPerPerson : BigDecimal.ZERO);
        }

        List<MonthSummaryCalculator.MemberSummaryResult> results =
                calculator.calculate(members, meals, bazar, utilityShare, rentShare);

        BigDecimal totalUtility = results.stream()
                .map(MonthSummaryCalculator.MemberSummaryResult::utilityShare)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal utilityPerPerson = activeCount == 0
                ? BigDecimal.ZERO
                : totalUtility.divide(BigDecimal.valueOf(activeCount), 2, RoundingMode.HALF_UP);

        int totalMeals = meals.values().stream().mapToInt(Integer::intValue).sum();
        BigDecimal totalBazar = bazar.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal perMeal = totalMeals == 0
                ? BigDecimal.ZERO
                : totalBazar.divide(BigDecimal.valueOf(totalMeals), 4, RoundingMode.HALF_UP);

        List<MonthSummaryDtos.MemberSummary> dtos = results.stream().map(r ->
                new MonthSummaryDtos.MemberSummary(
                        r.memberId(),
                        r.memberName(),
                        r.meals(),
                        r.bazar(),
                        r.mealCost(),
                        r.remaining(),
                        r.utilityShare(),
                        r.houseRentShare(),
                        r.payable()
                )
        ).toList();

        return new MonthSummaryDtos.MonthSummaryDto(
                monthId,
                totalMeals,
                totalBazar,
                totalUtility,
                perMeal,
                houseRent,
                rentPerPerson,
                utilityPerPerson,
                dtos
        );
    }

    public MonthSummaryDtos.MonthSummaryDto forMonth(BillingMonth month) {
        // Always compute live since month close is automated/dynamic now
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
