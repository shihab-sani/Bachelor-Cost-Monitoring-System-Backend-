package bachelor.costmonitoring.system.DTOs;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
    public record RefreshRequest(@NotBlank String refreshToken) {}
    public record ChangePasswordRequest(@NotBlank String currentPassword,
                                        @NotBlank @Size(min = 8) String newPassword) {}
    public record SetupAdminRequest(@NotBlank String name,
                                    @NotBlank @Email String email,
                                    @NotBlank @Size(min = 8) String password,
                                    String houseName) {}
    public record Tokens(String accessToken, String refreshToken) {}
    public record LoginResponse(Tokens tokens, UserDtos.UserDto user) {}
}
