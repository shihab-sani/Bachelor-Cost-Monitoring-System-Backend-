package bachelor.costmonitoring.system.DTOs;

import bachelor.costmonitoring.system.Entity.AccessLevel;
import bachelor.costmonitoring.system.Entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class UserDtos {
    public record UserDto(UUID id, String name, String email, Role role,
                          AccessLevel accessLevel, List<String> permissions,
                          boolean active, boolean mustChangePassword, Instant createdAt) {}

    public record CreateUserRequest(
            @NotBlank String name,
            @NotBlank @Email String email,
            @NotBlank String password,
            @NotNull AccessLevel accessLevel,
            List<String> permissions
    ) {}

    public record UpdateAccessRequest(
            @NotNull AccessLevel accessLevel,
            List<String> permissions
    ) {}
}
