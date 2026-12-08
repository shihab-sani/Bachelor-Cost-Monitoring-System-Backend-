package bachelor.costmonitoring.system.Security;

import bachelor.costmonitoring.system.Common.CustomUserDetails;
import bachelor.costmonitoring.system.Entity.User;
import bachelor.costmonitoring.system.Repositories.UserRepository;
import bachelor.costmonitoring.system.Services.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {

        String header = req.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            try {
                String token = header.substring(7);
                UUID userId = jwtService.extractUserId(token);
                User user = userRepository.findById(userId).orElse(null);
                if (user != null && user.isActive()) {
                    CustomUserDetails cud = new CustomUserDetails(user);
                    var auth = new UsernamePasswordAuthenticationToken(cud, null, cud.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            } catch (Exception ignored) { }
        }
        chain.doFilter(req, res);
    }

}
