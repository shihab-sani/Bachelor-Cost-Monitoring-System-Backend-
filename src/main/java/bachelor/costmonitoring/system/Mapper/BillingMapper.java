package bachelor.costmonitoring.system.Mapper;

import bachelor.costmonitoring.system.DTOs.BillingDtos;
import bachelor.costmonitoring.system.Entity.BillingMonth;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class BillingMapper {
    public BillingDtos.MonthDto toDto(BillingMonth m) {
        return new BillingDtos.MonthDto(
                m.getId(), m.getYear(), m.getMonth(), m.getStatus().name(),
                m.getClosedAt(),
                m.getHouseRent() != null ? m.getHouseRent() : BigDecimal.ZERO
        );
    }
}
