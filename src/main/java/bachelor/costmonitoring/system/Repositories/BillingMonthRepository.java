package bachelor.costmonitoring.system.Repositories;

import bachelor.costmonitoring.system.Entity.BillingMonth;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BillingMonthRepository extends JpaRepository<BillingMonth, UUID> {
    List<BillingMonth> findByHouseIdOrderByYearDescMonthDesc(UUID houseId);
    Optional<BillingMonth> findByHouseIdAndYearAndMonth(UUID houseId, int year, int month);
}
