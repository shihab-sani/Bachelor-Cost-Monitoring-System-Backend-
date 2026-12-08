package bachelor.costmonitoring.system.Services;

import bachelor.costmonitoring.system.Common.CurrentUser;
import bachelor.costmonitoring.system.Entity.Action;
import bachelor.costmonitoring.system.Entity.AuditLog;
import bachelor.costmonitoring.system.Entity.User;
import bachelor.costmonitoring.system.Repositories.AuditRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuditService {
    private final AuditRepository repo;

    @Transactional
    public void log(Action action, String entityType, String entityId,
                    String description, Object oldVal, Object newVal) {
        User u = CurrentUser.maybe();
        AuditLog log = new AuditLog();
        if (u != null) {
            log.setUserId(u.getId());
            log.setUserName(u.getName());
        }
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setDescription(description);
        log.setOldValue(oldVal == null ? null : Map.of("value", String.valueOf(oldVal)));
        log.setNewValue(newVal == null ? null : Map.of("value", String.valueOf(newVal)));
        try {
            var attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) log.setIp(attrs.getRequest().getRemoteAddr());
        } catch (Exception ignored) {}
        repo.save(log);
    }
}
