package bachelor.costmonitoring.system.Controller;

import bachelor.costmonitoring.system.Common.CurrentUser;
import bachelor.costmonitoring.system.DTOs.ChatDtos;
import bachelor.costmonitoring.system.Mapper.ChatMapper;
import bachelor.costmonitoring.system.Services.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {
    private final ChatService chatService;
    private final ChatMapper mapper;

    @GetMapping("/conversations")
    public List<ChatDtos.ConversationDto> conversations() {
        var group = chatService.ensureGroupConversation();
        var list = chatService.enrichedList(CurrentUser.require());
        // ensure the auto-created group is present
        if (list.stream().noneMatch(c -> c.id().equals(group.getId()))) {
            list = chatService.enrichedList(CurrentUser.require());
        }
        return list;
    }

    @GetMapping("/conversations/{id}/messages")
    public List<ChatDtos.MessageDto> messages(@PathVariable UUID id) {
        return chatService.messages(id).stream().map(mapper::toDto).toList();
    }
}
