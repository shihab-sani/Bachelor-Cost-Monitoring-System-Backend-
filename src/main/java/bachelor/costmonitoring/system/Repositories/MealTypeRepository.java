package bachelor.costmonitoring.system.Repositories;

import bachelor.costmonitoring.system.Entity.MealType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MealTypeRepository extends JpaRepository<MealType, UUID> {
    List<MealType> findByHouseIdAndActiveTrueOrderBySortOrderAsc(UUID houseId);
    List<MealType> findByHouseIdOrderBySortOrderAsc(UUID id);
}
