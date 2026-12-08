package bachelor.costmonitoring.system.Repositories.MessageRepositories;

import bachelor.costmonitoring.system.Entity.MessageEntity.ConversationParticipant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ConvParticipantRepository extends JpaRepository<ConversationParticipant, ConversationParticipant.Key> {
    List<ConversationParticipant> findByUserId(UUID userId);
    List<ConversationParticipant> findByConversationId(UUID conversationId);
}
