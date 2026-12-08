package bachelor.costmonitoring.system.DTOs;

import bachelor.costmonitoring.system.Entity.BillingMonth;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.time.Instant;
import java.util.UUID;

public final class BillingDtos {
    public record MonthDto(UUID id, int year, int month, String status, Instant closedAt) {}
    public record CreateMonthRequest(@Min(2000) int year, @Min(1) @Max(12) int month) {}
}
