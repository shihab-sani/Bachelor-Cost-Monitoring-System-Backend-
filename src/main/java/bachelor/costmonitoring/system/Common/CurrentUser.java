package bachelor.costmonitoring.system.Common;

import bachelor.costmonitoring.system.Entity.User;
import bachelor.costmonitoring.system.ExceptionHandler.ApiException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class CurrentUser {
    private CurrentUser() {}

    public static User require() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails cud)) {
            throw ApiException.forbidden("Not authenticated");
        }
        return cud.getUser();
    }

    public static User maybe() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails cud)) return null;
        return cud.getUser();
    }
}
