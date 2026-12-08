package bachelor.costmonitoring.system.Repositories;

import bachelor.costmonitoring.system.Entity.House;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface HouseRepository extends JpaRepository<House, UUID> {
    Optional<House> findFirstByOwnerId(UUID ownerId);
    Optional<House> findFirstByOrderByCreatedAtAsc();
}
