package bachelor.costmonitoring.system.Repositories;

import bachelor.costmonitoring.system.Entity.UtilityItems;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface UtilityItemRepository extends JpaRepository<UtilityItems, UUID> {
    List<UtilityItems> findByMonthId(UUID monthId);
}
