package bachelor.costmonitoring.system.Repositories;

import bachelor.costmonitoring.system.Entity.MonthSummary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MonthSummaryRepository extends JpaRepository<MonthSummary, UUID> {
    List<MonthSummary> findByMonthId(UUID monthId);
    long deleteByMonthId(UUID monthId);
}
