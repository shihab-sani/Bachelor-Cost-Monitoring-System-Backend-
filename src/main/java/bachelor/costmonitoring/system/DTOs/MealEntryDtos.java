package bachelor.costmonitoring.system.DTOs;

import bachelor.costmonitoring.system.Entity.MealEntry;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

public final class MealEntryDtos {
    public record MealDto(
            UUID id,
            UUID monthId,
            UUID memberId,
            LocalDate date,
            Map<String, Integer> mealCounts,
            Long version
    ) {}
    public record UpdateMealRequest(
            UUID id,
            UUID monthId,
            UUID memberId,
            LocalDate date,
            Map<String, Integer> mealCounts,
            Long version
    ) {}
}
