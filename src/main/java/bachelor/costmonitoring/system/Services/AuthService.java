package bachelor.costmonitoring.system.Services;

import bachelor.costmonitoring.system.DTOs.AuthDtos;
import bachelor.costmonitoring.system.Entity.*;
import bachelor.costmonitoring.system.ExceptionHandler.ApiException;
import bachelor.costmonitoring.system.Mapper.UserMapper;
import bachelor.costmonitoring.system.Repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepo;
    private final RefreshTokenRepository refreshRepo;
    private final HouseRepository houseRepo;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final AuditService audit;
    private final UserMapper userMapper;
    private final MemberRepository memberRepo;
    private final MealTypeRepository mealTypeRepo;

    @Value("${app.jwt.refresh-ttl-days}")
    private long refreshTtlDays;

    @Value("${app.setup.setup-token}")
    private String setupToken;

    @Transactional
    public AuthDtos.LoginResponse login(String email, String password) {
        User user = userRepo.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new BadCredentialsException("bad"));
        if (!user.isActive() || !encoder.matches(password, user.getPasswordHash())) {
            throw new BadCredentialsException("bad");
        }
        audit.log(Action.LOGIN, "User", user.getId().toString(),
                user.getName() + " signed in", null, user.getEmail());
        return new AuthDtos.LoginResponse(issueTokens(user), userMapper.toDto(user));
    }

    @Transactional
    public AuthDtos.Tokens refresh(String rawRefresh) {
        String hash = hash(rawRefresh);
        RefreshToken rt = refreshRepo.findByTokenHash(hash)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));
        if (rt.isRevoked() || rt.getExpiresAt().isBefore(Instant.now())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Refresh token expired");
        }
        User user = userRepo.findById(rt.getUserId())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
        // rotate
        rt.setRevoked(true);
        refreshRepo.save(rt);
        return issueTokens(user);
    }

    @Transactional
    public void logout(UUID userId) {
        refreshRepo.revokeAllForUser(userId);
    }

    @Transactional
    public void changePassword(UUID userId, String current, String next) {
        User user = userRepo.findById(userId).orElseThrow();
        if (!encoder.matches(current, user.getPasswordHash())) {
            throw ApiException.badRequest("Current password is incorrect");
        }
        user.setPasswordHash(encoder.encode(next));
        user.setMustChangePassword(false);
        userRepo.save(user);
        refreshRepo.revokeAllForUser(userId);
        audit.log(Action.UPDATE, "User", userId.toString(), "Password changed", null, null);
    }

    @Transactional
    public AuthDtos.LoginResponse setupFirstAdmin(String requestSetupToken, String name, String email,
                                                  String password, String houseName) {
        if (!setupToken.equals(requestSetupToken)) {
            throw ApiException.forbidden("Invalid setup token");
        }
        if (userRepo.countByRole(Role.ADMIN) > 0) {
            throw ApiException.conflict("Admin already exists");
        }
        if (userRepo.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("Email already in use");
        }
        User admin = new User();
        admin.setName(name);
        admin.setEmail(email.toLowerCase());
        admin.setPasswordHash(encoder.encode(password));
        admin.setRole(Role.ADMIN);
        admin.setAccessLevel(AccessLevel.FULL);
        admin.setPermissions(List.of());
        admin.setMustChangePassword(false);
        userRepo.save(admin);

        House house = new House();
        house.setName(houseName == null || houseName.isBlank() ? "My Mess" : houseName);
        house.setOwnerId(admin.getId());
        House savedHouse = houseRepo.save(house); // Capture the saved house to get the ID

        MealType lunch = new MealType();
        lunch.setHouseId(savedHouse.getId());
        lunch.setName("Lunch");
        lunch.setSortOrder(0);
        mealTypeRepo.save(lunch);

        MealType dinner = new MealType();
        dinner.setHouseId(savedHouse.getId());
        dinner.setName("Dinner");
        dinner.setSortOrder(1);
        mealTypeRepo.save(dinner);

        Member adminMember = new Member();
        adminMember.setHouseId(savedHouse.getId());
        adminMember.setName(admin.getName());
        adminMember.setUserId(admin.getId());
        adminMember.setActive(true);
        memberRepo.save(adminMember);

        audit.log(Action.CREATE, "User", admin.getId().toString(),
                "Admin created: " + admin.getEmail(), null, null);

        return new AuthDtos.LoginResponse(issueTokens(admin), userMapper.toDto(admin));
    }

    private AuthDtos.Tokens issueTokens(User user) {
        String access = jwt.generateAccess(user);
        String rawRefresh = UUID.randomUUID().toString() + UUID.randomUUID();
        RefreshToken rt = new RefreshToken();
        rt.setUserId(user.getId());
        rt.setTokenHash(hash(rawRefresh));
        rt.setExpiresAt(Instant.now().plus(refreshTtlDays, ChronoUnit.DAYS));
        refreshRepo.save(rt);
        return new AuthDtos.Tokens(access, rawRefresh);
    }

    private static String hash(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return Base64.getEncoder().encodeToString(md.digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) { throw new RuntimeException(e); }
    }
}
