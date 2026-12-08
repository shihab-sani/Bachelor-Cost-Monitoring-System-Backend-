package bachelor.costmonitoring.system.Services;

import bachelor.costmonitoring.system.Entity.DeviceToken;
import bachelor.costmonitoring.system.Repositories.DeviceTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PushService {
    private final DeviceTokenRepository tokenRepo;

    public void sendToUsers(List<UUID> userIds, String title, String body) {
        var tokens = tokenRepo.findByUserIdIn(userIds);
        for (DeviceToken t : tokens) {
            log.info("[push] → {} ({}) : {} — {}", t.getUserId(), t.getPlatform(), title, body);
        }
    }
}
