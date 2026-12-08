package bachelor.costmonitoring.system.Controller;

import bachelor.costmonitoring.system.Common.CurrentUser;
import bachelor.costmonitoring.system.DTOs.ChatDtos;
import bachelor.costmonitoring.system.Entity.DeviceToken;
import bachelor.costmonitoring.system.Repositories.DeviceTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
public class DeviceController {
    private final DeviceTokenRepository repo;

    @PostMapping
    public void register(@RequestBody ChatDtos.RegisterTokenRequest req) {
        var userId = CurrentUser.require().getId();
        repo.deleteByFcmToken(req.fcmToken());
        DeviceToken t = new DeviceToken();
        t.setUserId(userId);
        t.setFcmToken(req.fcmToken());
        t.setPlatform(req.platform());
        repo.save(t);
    }
}
