package bachelor.costmonitoring.system.Repositories;

import bachelor.costmonitoring.system.Entity.MealEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MealEntryRepository extends JpaRepository<MealEntry, UUID> {
    List<MealEntry> findByMonthId(UUID monthId);
    Optional<MealEntry> findByMonthIdAndMemberIdAndEntryDate(UUID monthId, UUID memberId, java.time.LocalDate date);
    List<MealEntry> findByMemberIdAndEntryDateGreaterThanEqual(UUID memberId, LocalDate today);
}
