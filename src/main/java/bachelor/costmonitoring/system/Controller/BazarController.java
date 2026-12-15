package bachelor.costmonitoring.system.Controller;

import bachelor.costmonitoring.system.DTOs.BazarDtos;
import bachelor.costmonitoring.system.Mapper.BazarItemMapper;
import bachelor.costmonitoring.system.Services.BazarService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BazarController {
    private final BazarService service;
    private final BazarItemMapper mapper;

    @GetMapping("/months/{monthId}/bazar")
    public List<BazarDtos.BazarDto> list(@PathVariable UUID monthId) {
        return service.list(monthId).stream().map(mapper::toDto).toList();
    }

    @PostMapping("/months/{monthId}/bazar")
    @PreAuthorize("@perm.can(authentication, 'BAZAR_EDIT') or @perm.isAdmin(authentication)")
    public BazarDtos.BazarDto create(@PathVariable UUID monthId, @Valid @RequestBody BazarDtos.CreateBazarRequest req) {
        return mapper.toDto(service.create(monthId, req));
    }

    @PutMapping("/bazar/{id}")
    @PreAuthorize("@perm.can(authentication, 'BAZAR_EDIT') or @perm.isAdmin(authentication)")
    public BazarDtos.BazarDto update(@PathVariable UUID id, @Valid @RequestBody BazarDtos.UpdateBazarRequest req) {
        return mapper.toDto(service.update(id, req));
    }

    @DeleteMapping("/bazar/{id}")
    @PreAuthorize("@perm.can(authentication, 'BAZAR_EDIT') or @perm.isAdmin(authentication)")
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
