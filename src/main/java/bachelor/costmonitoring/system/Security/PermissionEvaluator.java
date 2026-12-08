package bachelor.costmonitoring.system.Security;

import bachelor.costmonitoring.system.Common.CustomUserDetails;
import bachelor.costmonitoring.system.Entity.AccessLevel;
import bachelor.costmonitoring.system.Entity.Role;
import bachelor.costmonitoring.system.Entity.User;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("perm")
public class PermissionEvaluator {
    public boolean can(Authentication authentication, String permission) {
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails cud)) {
            return false;
        }
        User u = cud.getUser();
        if (u == null || !u.isActive()) return false;
        if (u.getRole() == Role.ADMIN) return true;
        if (u.getAccessLevel() == AccessLevel.FULL) return true;
        if (u.getAccessLevel() == AccessLevel.READ_ONLY) return false;
        return u.getPermissions() != null && u.getPermissions().contains(permission);
    }

    public boolean isAdmin(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails cud)) {
            return false;
        }
        return cud.getUser().getRole() == Role.ADMIN;
    }
}
