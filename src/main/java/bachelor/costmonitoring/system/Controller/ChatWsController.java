package bachelor.costmonitoring.system.Controller;

import bachelor.costmonitoring.system.DTOs.ChatDtos;
import bachelor.costmonitoring.system.Services.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class ChatWsController {
    private final ChatService chatService;

    @MessageMapping("/chat.send")
    public void send(@Payload ChatDtos.SendMessageRequest req) {
        chatService.send(req.conversationId(), req.body());
    }
}
