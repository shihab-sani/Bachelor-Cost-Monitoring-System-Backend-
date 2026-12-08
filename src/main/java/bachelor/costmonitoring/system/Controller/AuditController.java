package bachelor.costmonitoring.system.Controller;

import bachelor.costmonitoring.system.DTOs.AuditDtos;
import bachelor.costmonitoring.system.Repositories.AuditRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuditController {
    private final AuditRepository repo;

    @GetMapping("/audit")
    public List<AuditDtos.AuditDto> list(@RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "100") int size) {
        return repo.findAllByOrderByCreatedAtDesc(PageRequest.of(page, size))
                .map(a -> new AuditDtos.AuditDto(a.getId(), a.getUserId(), a.getUserName(),
                        a.getAction().name(), a.getEntityType(), a.getEntityId(),
                        a.getDescription(), a.getCreatedAt()))
                .getContent();
    }
}
