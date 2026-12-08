package bachelor.costmonitoring.system.Mapper;

import bachelor.costmonitoring.system.DTOs.BazarDtos;
import bachelor.costmonitoring.system.Entity.BazarItem;
import org.springframework.stereotype.Component;

@Component
public class BazarItemMapper {
    public BazarDtos.BazarDto toDto(BazarItem b) {
        return new BazarDtos.BazarDto(b.getId(), b.getMonthId(), b.getMemberId(), b.getEntryDate(),
                b.getItemName(), b.getPrice(), b.getVersion());
    }
}
