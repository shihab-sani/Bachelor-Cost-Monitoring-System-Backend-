package bachelor.costmonitoring.system.Controller;

import bachelor.costmonitoring.system.DTOs.MealEntryDtos;
import bachelor.costmonitoring.system.Mapper.MealEntryMapper;
import bachelor.costmonitoring.system.Services.MealService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/months/{monthId}/meals")
@RequiredArgsConstructor
public class MealEntryController {
    private final MealService service;
    private final MealEntryMapper mealEntryMapper;

    @GetMapping
    @PreAuthorize("isAuthenticated()") // <--- CHANGED: Anyone logged in can READ meals
    public List<MealEntryDtos.MealDto> list(@PathVariable UUID monthId) {
        service.ensureGrid(monthId);
        return service.list(monthId).stream().map(mealEntryMapper::toDto).toList();
    }

    @PutMapping
    @PreAuthorize("@perm.can(authentication, 'MEAL_EDIT') or @perm.isAdmin(authentication)")
    public MealEntryDtos.MealDto update(@PathVariable UUID monthId, @RequestBody MealEntryDtos.UpdateMealRequest req) {
        var safe = new MealEntryDtos.UpdateMealRequest(req.id(), monthId, req.memberId(), req.date(),
                req.mealCounts(), req.version());
        return mealEntryMapper.toDto(service.update(safe));
    }
}
