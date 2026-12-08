package bachelor.costmonitoring.system.Mapper;

import bachelor.costmonitoring.system.DTOs.MemberDtos;
import bachelor.costmonitoring.system.Entity.Member;
import org.springframework.stereotype.Component;

@Component
public class MemberMapper {
    public MemberDtos.MemberDto toDto(Member m) {
        return new MemberDtos.MemberDto(m.getId(), m.getName(), m.getUserId(), m.isActive(), m.getMealPreference(), m.getCustomMealCounts());
    }
}
