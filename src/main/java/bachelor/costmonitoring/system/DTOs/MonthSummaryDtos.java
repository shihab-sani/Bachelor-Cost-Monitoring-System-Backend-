package bachelor.costmonitoring.system.DTOs;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public final class MonthSummaryDtos {
    public record MemberSummary(
            UUID memberId, String memberName, int meals,
            BigDecimal bazar, BigDecimal mealCost, BigDecimal remaining,
            BigDecimal utilityShare, BigDecimal houseRentShare, BigDecimal payable) {}

    public record MonthSummaryDto(
            UUID monthId, int totalMeals, BigDecimal totalBazar,
            BigDecimal totalUtility, BigDecimal perMealRate,
            BigDecimal totalHouseRent, BigDecimal houseRentPerPerson,
            BigDecimal utilityPerPerson,
            List<MemberSummary> members) {}
}
