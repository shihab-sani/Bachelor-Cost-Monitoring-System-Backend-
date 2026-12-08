package bachelor.costmonitoring.system.Repositories;

import bachelor.costmonitoring.system.Entity.Role;
import bachelor.costmonitoring.system.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    long countByRole(Role role);
}
