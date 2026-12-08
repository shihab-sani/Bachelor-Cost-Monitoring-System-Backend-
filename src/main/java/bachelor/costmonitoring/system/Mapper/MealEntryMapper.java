package bachelor.costmonitoring.system.Mapper;

import bachelor.costmonitoring.system.DTOs.MealEntryDtos;
import bachelor.costmonitoring.system.Entity.MealEntry;
import org.springframework.stereotype.Component;

import java.util.HashMap;

@Component
public class MealEntryMapper {
    public MealEntryDtos.MealDto toDto(MealEntry m) {
        // If mealCounts is null (e.g. old data), pass an empty map instead of crashing
        var counts = m.getMealCounts() != null ? m.getMealCounts() : new HashMap<String, Integer>();

        return new MealEntryDtos.MealDto(
                m.getId(),
                m.getMonthId(),
                m.getMemberId(),
                m.getEntryDate(),
                counts,
                m.getVersion()
        );
    }
}
