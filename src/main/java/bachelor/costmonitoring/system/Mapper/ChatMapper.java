package bachelor.costmonitoring.system.Mapper;

import bachelor.costmonitoring.system.DTOs.ChatDtos;
import bachelor.costmonitoring.system.Entity.MessageEntity.Message;
import org.springframework.stereotype.Component;

@Component
public class ChatMapper {
    public ChatDtos.MessageDto toDto(Message m) {
        return new ChatDtos.MessageDto(m.getId(), m.getConversationId(), m.getSenderId(),
                m.getSenderName(), m.getBody(), m.getCreatedAt(), m.isSystem());
    }
}
