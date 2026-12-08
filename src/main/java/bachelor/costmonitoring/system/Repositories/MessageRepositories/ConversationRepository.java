package bachelor.costmonitoring.system.Repositories.MessageRepositories;

import bachelor.costmonitoring.system.Entity.MessageEntity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ConversationRepository extends JpaRepository<Conversation, UUID> {
    List<Conversation> findByHouseId(UUID houseId);
}
