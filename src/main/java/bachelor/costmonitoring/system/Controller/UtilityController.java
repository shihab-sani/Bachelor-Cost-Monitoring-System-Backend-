package bachelor.costmonitoring.system.Controller;

import bachelor.costmonitoring.system.DTOs.UtilityDtos;
import bachelor.costmonitoring.system.Mapper.UtilityMapper;
import bachelor.costmonitoring.system.Services.UtilityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UtilityController {
    private final UtilityService service;
    private final UtilityMapper mapper;

    @GetMapping("/months/{monthId}/utilities")
    public List<UtilityDtos.UtilityDto> list(@PathVariable UUID monthId) {
        return service.list(monthId).stream().map(mapper::toDto).toList();
    }

    @PostMapping("/months/{monthId}/utilities")
    @PreAuthorize("@perm.can(authentication, 'UTILITY_EDIT') or @perm.isAdmin(authentication)")
    public UtilityDtos.UtilityDto create(@PathVariable UUID monthId, @Valid @RequestBody UtilityDtos.CreateUtilityRequest req) {
        return mapper.toDto(service.create(monthId, req));
    }

    @DeleteMapping("/utilities/{id}")
    @PreAuthorize("@perm.can(authentication, 'UTILITY_EDIT') or @perm.isAdmin(authentication)")
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
