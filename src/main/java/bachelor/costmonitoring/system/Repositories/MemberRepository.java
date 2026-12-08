package bachelor.costmonitoring.system.Repositories;

import bachelor.costmonitoring.system.Entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MemberRepository extends JpaRepository<Member, UUID> {
    List<Member> findByHouseIdOrderByNameAsc(UUID houseId);
}
