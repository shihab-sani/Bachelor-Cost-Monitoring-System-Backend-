package bachelor.costmonitoring.system.Mapper;

import bachelor.costmonitoring.system.DTOs.UtilityDtos;
import bachelor.costmonitoring.system.Entity.UtilityItems;
import org.springframework.stereotype.Component;

@Component
public class UtilityMapper {
    public UtilityDtos.UtilityDto toDto(UtilityItems u) {
        return new UtilityDtos.UtilityDto(u.getId(), u.getMonthId(), u.getName(), u.getAmount(),
                u.getSplitType(), u.getFixedPerPerson());
    }
}
