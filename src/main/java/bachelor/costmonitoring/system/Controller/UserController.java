package bachelor.costmonitoring.system.Controller;

import bachelor.costmonitoring.system.Common.CurrentUser;
import bachelor.costmonitoring.system.DTOs.UserDtos;
import bachelor.costmonitoring.system.Mapper.UserMapper;
import bachelor.costmonitoring.system.Services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final UserMapper userMapper;

    @GetMapping("/me")
    public UserDtos.UserDto me() {
        return userMapper.toDto(CurrentUser.require());
    }

    @GetMapping
    @PreAuthorize("@perm.isAdmin(authentication)")
    public List<UserDtos.UserDto> list() {
        return userService.all().stream().map(userMapper::toDto).toList();
    }

    @PostMapping
    @PreAuthorize("@perm.isAdmin(authentication)")
    public UserDtos.UserDto create(@Valid @RequestBody UserDtos.CreateUserRequest req) {
        return userMapper.toDto(userService.create(
                req.name(), req.email(), req.password(), req.accessLevel(), req.permissions()));
    }

    @PutMapping("/{id}/access")
    @PreAuthorize("@perm.isAdmin(authentication)")
    public void updateAccess(@PathVariable UUID id, @Valid @RequestBody UserDtos.UpdateAccessRequest req) {
        userService.updateAccess(id, req.accessLevel(), req.permissions());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@perm.isAdmin(authentication)")
    public void delete(@PathVariable UUID id) {
        userService.deactivate(id);
    }
}
