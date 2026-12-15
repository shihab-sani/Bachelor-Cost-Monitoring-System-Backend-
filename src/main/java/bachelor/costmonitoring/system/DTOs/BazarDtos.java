package bachelor.costmonitoring.system.DTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public final class BazarDtos {
    public record BazarDto(UUID id, UUID monthId, UUID memberId, LocalDate date,
                           String itemName, BigDecimal price, Long version) {}
    public record CreateBazarRequest(
            @NotNull UUID memberId,
            @NotNull LocalDate date,
            @NotBlank String itemName,
            @NotNull @Positive BigDecimal price
    ) {}

    public record UpdateBazarRequest(
            @NotNull UUID memberId,
            @NotNull LocalDate date,
            @NotBlank String itemName,
            @NotNull @Positive BigDecimal price
    ) {}
}
