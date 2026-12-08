package bachelor.costmonitoring.system.Calculations;

import bachelor.costmonitoring.system.Entity.Member;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class MonthSummaryCalculator {
    public List<MemberSummaryResult> calculate(
            List<Member> members,
            Map<UUID, Integer> mealsByMember,
            Map<UUID, BigDecimal> bazarByMember,
            Map<UUID, BigDecimal> utilityShareByMember) {

        int totalMeals = mealsByMember.values().stream().mapToInt(Integer::intValue).sum();
        BigDecimal totalBazar = bazarByMember.values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal perMeal = totalMeals == 0
                ? BigDecimal.ZERO
                : totalBazar.divide(BigDecimal.valueOf(totalMeals), 4, RoundingMode.HALF_UP);

        return members.stream().map(m -> {
            int meals = mealsByMember.getOrDefault(m.getId(), 0);
            BigDecimal bazar = bazarByMember.getOrDefault(m.getId(), BigDecimal.ZERO);
            BigDecimal mealCost = perMeal.multiply(BigDecimal.valueOf(meals))
                    .setScale(2, RoundingMode.HALF_UP);
            BigDecimal remaining = bazar.subtract(mealCost);
            BigDecimal utility = utilityShareByMember.getOrDefault(m.getId(), BigDecimal.ZERO)
                    .setScale(2, RoundingMode.HALF_UP);
            BigDecimal payable = utility.subtract(remaining)
                    .setScale(2, RoundingMode.HALF_UP);
            return new MemberSummaryResult(m.getId(), m.getName(), meals, bazar,
                    mealCost, remaining, utility, payable, perMeal);
        }).toList();
    }

    public record MemberSummaryResult(
            UUID memberId, String memberName, int meals,
            BigDecimal bazar, BigDecimal mealCost, BigDecimal remaining,
            BigDecimal utilityShare, BigDecimal payable, BigDecimal perMealRate) {}
}
