package bachelor.costmonitoring.system.DTOs;

import java.time.Instant;
import java.util.UUID;

public final class ChatDtos {
    public record ConversationDto(UUID id, String type, String name,
                                  String lastMessage, Instant lastMessageAt, int unreadCount) {}
    public record MessageDto(UUID id, UUID conversationId, UUID senderId, String senderName,
                             String body, Instant createdAt, boolean system) {}
    public record SendMessageRequest(UUID conversationId, String body) {}
    public record RegisterTokenRequest(String fcmToken, String platform) {}
}
