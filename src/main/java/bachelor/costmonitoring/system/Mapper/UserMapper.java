package bachelor.costmonitoring.system.Mapper;

import bachelor.costmonitoring.system.DTOs.UserDtos;
import bachelor.costmonitoring.system.Entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public UserDtos.UserDto toDto(User u) {
        return new UserDtos.UserDto(u.getId(), u.getName(), u.getEmail(), u.getRole(),
                u.getAccessLevel(), u.getPermissions(), u.isActive(),
                u.isMustChangePassword(), u.getCreatedAt());
    }
}
