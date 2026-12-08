package bachelor.costmonitoring.system.Controller;

import bachelor.costmonitoring.system.Common.CurrentUser;
import bachelor.costmonitoring.system.DTOs.AuthDtos;
import bachelor.costmonitoring.system.Services.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/auth/login")
    public AuthDtos.LoginResponse login(@Valid @RequestBody AuthDtos.LoginRequest req) {
        return authService.login(req.email(), req.password());
    }

    @PostMapping("/auth/refresh")
    public AuthDtos.Tokens refresh(@Valid @RequestBody AuthDtos.RefreshRequest req) {
        return authService.refresh(req.refreshToken());
    }

    @PostMapping("/auth/logout")
    public void logout() {
        authService.logout(CurrentUser.require().getId());
    }

    @PostMapping("/auth/change-password")
    public void changePassword(@Valid @RequestBody AuthDtos.ChangePasswordRequest req) {
        authService.changePassword(CurrentUser.require().getId(), req.currentPassword(), req.newPassword());
    }

    @PostMapping("/setup/admin")
    public AuthDtos.LoginResponse setup(
            @RequestHeader("X-Setup-Token") String token,
            @Valid @RequestBody AuthDtos.SetupAdminRequest req) {
        return authService.setupFirstAdmin(token, req.name(), req.email(), req.password(), req.houseName());
    }
}
