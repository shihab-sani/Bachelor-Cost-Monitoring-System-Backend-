package bachelor.costmonitoring.system.Services;

import bachelor.costmonitoring.system.Entity.AccessLevel;
import bachelor.costmonitoring.system.Entity.Action;
import bachelor.costmonitoring.system.Entity.Role;
import bachelor.costmonitoring.system.Entity.User;
import bachelor.costmonitoring.system.Entity.Member;
import bachelor.costmonitoring.system.ExceptionHandler.ApiException;
import bachelor.costmonitoring.system.Repositories.MemberRepository;
import bachelor.costmonitoring.system.Repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final AuditService audit;
    private final MemberRepository memberRepo;
    private final HouseService houseService;

    public List<User> all() { return repo.findAll(); }

    public User find(UUID id) {
        return repo.findById(id).orElseThrow(() -> ApiException.notFound("User not found"));
    }

    @Transactional
    public User create(String name, String email, String rawPassword,
                       AccessLevel accessLevel, List<String> permissions) {
        if (repo.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("Email already in use");
        }
        User u = new User();
        u.setName(name);
        u.setEmail(email.toLowerCase());
        u.setPasswordHash(encoder.encode(rawPassword));
        u.setRole(Role.USER);
        u.setAccessLevel(accessLevel);
        u.setPermissions(permissions == null ? List.of() : permissions);
        u.setMustChangePassword(true);
        User saved = repo.save(u);

        Member userMember = new Member();
        userMember.setHouseId(houseService.currentHouse().getId()); // Inject HouseService
        userMember.setName(saved.getName());
        userMember.setUserId(saved.getId());
        userMember.setActive(true);
        memberRepo.save(userMember);

        audit.log(Action.CREATE, "User", saved.getId().toString(),
                "Created user " + saved.getEmail(), null, saved.getEmail());
        return saved;
    }

    @Transactional
    public void updateAccess(UUID id, AccessLevel accessLevel, List<String> permissions) {
        User u = find(id);
        if (u.getRole() == Role.ADMIN) throw ApiException.badRequest("Cannot change admin access");
        String oldSummary = u.getAccessLevel() + " " + u.getPermissions();
        u.setAccessLevel(accessLevel);
        u.setPermissions(permissions == null ? List.of() : permissions);
        repo.save(u);
        audit.log(Action.UPDATE, "User", id.toString(),
                "Updated access for " + u.getEmail(), oldSummary, accessLevel + " " + permissions);
    }

    @Transactional
    public void deactivate(UUID id) {
        User u = find(id);
        if (u.getRole() == Role.ADMIN) throw ApiException.badRequest("Cannot delete admin");
        u.setActive(false);
        repo.save(u);
        audit.log(Action.DELETE, "User", id.toString(), "Deactivated user " + u.getEmail(), u.getEmail(), null);
    }
}
