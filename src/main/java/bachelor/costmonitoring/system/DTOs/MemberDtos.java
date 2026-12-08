package bachelor.costmonitoring.system.DTOs;

import jakarta.validation.constraints.NotBlank;

import java.util.Map;
import java.util.UUID;

public final class MemberDtos {
    public record MemberDto(UUID id, String name, UUID userId, boolean active,
                            String mealPreference, Map<String, Integer> customMealCounts) {}
    public record UpdatePreferenceRequest(String mealPreference, Map<String, Integer> customMealCounts) {}
    public record CreateMemberRequest(@NotBlank String name, UUID userId) {}
    public record UpdateMemberRequest(@NotBlank String name, Boolean active, UUID userId) {}
}
