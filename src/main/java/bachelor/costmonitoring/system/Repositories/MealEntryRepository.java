package bachelor.costmonitoring.system.Repositories;

import bachelor.costmonitoring.system.Entity.MealEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MealEntryRepository extends JpaRepository<MealEntry, UUID> {
    List<MealEntry> findByMonthId(UUID monthId);
    Optional<MealEntry> findByMonthIdAndMemberIdAndEntryDate(UUID monthId, UUID memberId, java.time.LocalDate date);
    long deleteByMonthId(UUID monthId);
}
