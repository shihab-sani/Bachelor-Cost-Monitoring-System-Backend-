package bachelor.costmonitoring.system.Config;

import bachelor.costmonitoring.system.Common.CustomUserDetails;
import bachelor.costmonitoring.system.Repositories.UserRepository;
import bachelor.costmonitoring.system.Services.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JwtStompInterceptor implements ChannelInterceptor {
    private final JwtService jwt;
    private final UserRepository userRepo;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        var accessor = StompHeaderAccessor.wrap(message);
        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            String token = extractToken(accessor);
            if (token == null) throw new IllegalArgumentException("Missing token");
            UUID userId = jwt.extractUserId(token);
            var user = userRepo.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));
            var cud = new CustomUserDetails(user);
            var auth = new UsernamePasswordAuthenticationToken(cud, null, cud.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(auth);
            accessor.setUser(auth);
        }
        return message;
    }

    private String extractToken(StompHeaderAccessor accessor) {
        // 1) custom header
        var headerToken = accessor.getFirstNativeHeader("Authorization");
        if (headerToken != null && headerToken.startsWith("Bearer ")) {
            return headerToken.substring(7);
        }
        // 2) query param ?token=...
        var si = accessor.getSessionAttributes();
        if (si != null && si.get("token") != null) return si.get("token").toString();
        return null;
    }
}
