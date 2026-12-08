package bachelor.costmonitoring.system.DTOs;

import bachelor.costmonitoring.system.Entity.SplitType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public final class UtilityDtos {
    public record UtilityDto(UUID id, UUID monthId, String name, BigDecimal amount,
                             SplitType splitType, BigDecimal fixedPerPerson) {}
    public record CreateUtilityRequest(
            @NotBlank String name,
            @NotNull @Positive BigDecimal amount,
            @NotNull SplitType splitType,
            BigDecimal fixedPerPerson,
            Map<UUID, BigDecimal> customShares
    ) {}
}
