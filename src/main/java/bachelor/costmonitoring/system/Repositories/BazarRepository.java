package bachelor.costmonitoring.system.Repositories;

import bachelor.costmonitoring.system.Entity.BazarItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BazarRepository extends JpaRepository<BazarItem, UUID> {
    List<BazarItem> findByMonthIdOrderByEntryDateDesc(UUID monthId);
}
