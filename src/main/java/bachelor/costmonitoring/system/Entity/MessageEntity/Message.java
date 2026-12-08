package bachelor.costmonitoring.system.Entity.MessageEntity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "messages")
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "conversation_id", nullable = false)
    private UUID conversationId;

    @Column(name = "sender_id")
    private UUID senderId;

    @Column(name = "sender_name", length = 120)
    private String senderName;

    @Column(nullable = false)
    private String body;

    @Column(nullable = false)
    private boolean system = false;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
}
