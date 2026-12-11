package bachelor.costmonitoring.system.Controller;

import bachelor.costmonitoring.system.Entity.MealType;
import bachelor.costmonitoring.system.Services.MealTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/meal-types")
@RequiredArgsConstructor
public class MealTypeController {
    private final MealTypeService service;

    @GetMapping
    public List<MealType> list(@RequestParam(defaultValue = "false") boolean includeInactive) {
        if (includeInactive) {
            return service.listAll(); // You'll need to add this method to Service to fetch all types
        }
        return service.list();
    }

    @PostMapping
    @PreAuthorize("@perm.isAdmin(authentication)")
    public MealType create(@RequestBody Map<String, String> body) {
        return service.create(body.get("name"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@perm.isAdmin(authentication)")
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
