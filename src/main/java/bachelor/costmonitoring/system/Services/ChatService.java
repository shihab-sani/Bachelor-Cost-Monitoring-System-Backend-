package bachelor.costmonitoring.system.Services;

import bachelor.costmonitoring.system.Common.CurrentUser;
import bachelor.costmonitoring.system.DTOs.ChatDtos;
import bachelor.costmonitoring.system.Entity.MessageEntity.Conversation;
import bachelor.costmonitoring.system.Entity.MessageEntity.ConversationParticipant;
import bachelor.costmonitoring.system.Entity.MessageEntity.Message;
import bachelor.costmonitoring.system.Entity.User;
import bachelor.costmonitoring.system.ExceptionHandler.ApiException;
import bachelor.costmonitoring.system.Mapper.ChatMapper;
import bachelor.costmonitoring.system.Repositories.MessageRepositories.ConvParticipantRepository;
import bachelor.costmonitoring.system.Repositories.MessageRepositories.ConversationRepository;
import bachelor.costmonitoring.system.Repositories.MessageRepositories.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatService {
    private final ConversationRepository convRepo;
    private final MessageRepository msgRepo;
    private final ConvParticipantRepository partRepo;
    private final HouseService houseService;
    private final SimpMessagingTemplate messagingTemplate;
    private final PushService pushService;
    private final ChatMapper mapper;

    public List<Conversation> listForCurrentUser() {
        return convRepo.findByHouseId(houseService.currentHouse().getId());
    }

    public List<Message> messages(UUID conversationId) {
        return msgRepo.findByConversationIdOrderByCreatedAtAsc(conversationId);
    }

    @Transactional
    public Message send(UUID conversationId, String body) {
        if (body == null || body.isBlank()) throw ApiException.badRequest("Empty message");
        Conversation conv = convRepo.findById(conversationId)
                .orElseThrow(() -> ApiException.notFound("Conversation not found"));
        User sender = CurrentUser.require();
        Message msg = new Message();
        msg.setConversationId(conv.getId());
        msg.setSenderId(sender.getId());
        msg.setSenderName(sender.getName());
        msg.setBody(body);
        Message saved = msgRepo.save(msg);

        // broadcast over STOMP
        messagingTemplate.convertAndSend("/topic/conv." + conv.getId(), mapper.toDto(saved));

        // push to other participants
        var others = partRepo.findByConversationId(conv.getId()).stream()
                .map(ConversationParticipant::getUserId)
                .filter(id -> !id.equals(sender.getId()))
                .toList();
        if (!others.isEmpty()) {
            pushService.sendToUsers(others, sender.getName(), body);
        }
        return saved;
    }

    @Transactional
    public Message sendSystem(UUID conversationId, String body) {
        Message msg = new Message();
        msg.setConversationId(conversationId);
        msg.setBody(body);
        msg.setSystem(true);
        Message saved = msgRepo.save(msg);
        messagingTemplate.convertAndSend("/topic/conv." + conversationId, mapper.toDto(saved));
        return saved;
    }

    @Transactional
    public Conversation ensureGroupConversation() {
        UUID houseId = houseService.currentHouse().getId();
        return convRepo.findByHouseId(houseId).stream()
                .filter(c -> "GROUP".equals(c.getType()))
                .findFirst()
                .orElseGet(() -> {
                    Conversation c = new Conversation();
                    c.setHouseId(houseId);
                    c.setType("GROUP");
                    c.setName("House Chat");
                    return convRepo.save(c);
                });
    }

    public List<ChatDtos.ConversationDto> enrichedList(User me) {
        var convs = listForCurrentUser();
        var participants = partRepo.findByUserId(me.getId()).stream()
                .collect(Collectors.toMap(ConversationParticipant::getConversationId, p -> p));
        return convs.stream().map(c -> {
            var msgs = msgRepo.findTop50ByConversationIdOrderByCreatedAtDesc(c.getId());
            Message last = msgs.isEmpty() ? null : msgs.getFirst();
            var p = participants.get(c.getId());
            Instant since = p == null ? null : p.getLastReadAt();
            int unread = since == null ? msgs.size() : (int) msgs.stream()
                    .filter(m -> m.getCreatedAt().isAfter(since) && !Objects.equals(m.getSenderId(), me.getId()))
                    .count();
            return new ChatDtos.ConversationDto(c.getId(), c.getType(), c.getName(),
                    last == null ? null : last.getBody(),
                    last == null ? null : last.getCreatedAt(),
                    unread);
        }).toList();
    }
}
