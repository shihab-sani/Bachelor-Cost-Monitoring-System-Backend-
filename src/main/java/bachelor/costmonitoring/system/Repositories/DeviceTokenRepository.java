package bachelor.costmonitoring.system.Repositories;

import bachelor.costmonitoring.system.Entity.DeviceToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DeviceTokenRepository extends JpaRepository<DeviceToken, UUID> {
    List<DeviceToken> findByUserIdIn(List<UUID> userIds);
    void deleteByFcmToken(String fcmToken);
}
