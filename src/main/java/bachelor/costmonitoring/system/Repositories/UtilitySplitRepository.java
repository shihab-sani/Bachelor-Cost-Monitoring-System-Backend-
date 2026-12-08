package bachelor.costmonitoring.system.Repositories;

import bachelor.costmonitoring.system.Entity.UtilitySplit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface UtilitySplitRepository extends JpaRepository<UtilitySplit, UUID> {
    List<UtilitySplit> findByUtilityItemId(UUID utilityItemId);
    List<UtilitySplit> findByUtilityItemIdIn(List<UUID> ids);
}
