package bachelor.costmonitoring.system.DTOs;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public final class BillingDtos {
    public record MonthDto(UUID id, int year, int month, String status, Instant closedAt, BigDecimal houseRent) {}
    public record UpdateHouseRentRequest(@NotNull @DecimalMin("0.0") BigDecimal houseRent) {}
    public record CreateMonthRequest(@Min(2000) int year, @Min(1) @Max(12) int month) {}
}
