package bachelor.costmonitoring.system.Services;

import bachelor.costmonitoring.system.Entity.MealType;
import bachelor.costmonitoring.system.ExceptionHandler.ApiException;
import bachelor.costmonitoring.system.Repositories.MealTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MealTypeService {
    private final MealTypeRepository repo;
    private final HouseService houseService;

    public List<MealType> list() {
        return repo.findByHouseIdAndActiveTrueOrderBySortOrderAsc(houseService.currentHouse().getId());
    }

    @Transactional
    public MealType create(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw ApiException.badRequest("Name cannot be empty");
        }

        MealType type = new MealType();
        type.setHouseId(houseService.currentHouse().getId());
        type.setName(name.trim());

        // Set sort order to be at the end
        List<MealType> existing = list();
        type.setSortOrder(existing.isEmpty() ? 0 : existing.get(existing.size() - 1).getSortOrder() + 1);

        return repo.save(type);
    }

    @Transactional
    public void delete(UUID id) {
        MealType type = repo.findById(id)
                .orElseThrow(() -> ApiException.notFound("Meal type not found"));
        type.setActive(false); // Soft delete to preserve historical data
        repo.save(type);
    }
}
