package com.example.tgserver.controller;

import com.example.tgserver.dto.ChatDto;
import com.example.tgserver.dto.MessageDTO;
import com.example.tgserver.entity.Chat;
import com.example.tgserver.entity.Message;
import com.example.tgserver.service.ChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chat")
public class ChatRestController {

    private final ChatService chatService;

    public ChatRestController(ChatService chatService) {
        this.chatService = chatService;
    }

    // Получить список чатов пользователя
    @GetMapping("/list")
    public ResponseEntity<?> getUserChats(@RequestParam Long userId) {
        List<Chat> chats = chatService.getUserChats(userId);
        List<ChatDto> dtos = chats.stream().map(chat -> {
            ChatDto dto = new ChatDto();
            dto.setId(chat.getId());
            // Для имени чата используем имена участников (кроме себя)
            String chatName = chat.getParticipants().stream()
                    .filter(p -> !p.getUser().getId().equals(userId))
                    .map(p -> p.getUser().getDisplayName() != null ? p.getUser().getDisplayName() : p.getUser().getUsername())
                    .collect(Collectors.joining(", "));
            dto.setChatName(chatName);
            // Последнее сообщение можно получить отдельно, пока заглушка
            dto.setLastMessage("");
            dto.setParticipants(chat.getParticipants().stream().map(p -> {
                ChatDto.ParticipantDto pd = new ChatDto.ParticipantDto();
                pd.setUserId(p.getUser().getId());
                pd.setUsername(p.getUser().getUsername());
                pd.setDisplayName(p.getUser().getDisplayName());
                return pd;
            }).collect(Collectors.toList()));
            return dto;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    // Получить сообщения чата
    @GetMapping("/{chatId}/messages")
    public ResponseEntity<?> getMessages(@PathVariable Long chatId, @RequestParam Long userId) {
        List<Message> messages = chatService.getChatMessages(chatId, userId);
        List<MessageDTO> dtos = messages.stream().map(m -> new MessageDTO(
                m.getId(),
                m.getChat().getId(),
                m.getSender().getId(),
                m.getText(),
                m.getSentAt().toInstant(ZoneOffset.UTC).toEpochMilli()
        )).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    // Создать или получить приватный чат между двумя пользователями
    @PostMapping("/private")
    public ResponseEntity<?> getOrCreatePrivateChat(@RequestParam Long user1Id, @RequestParam Long user2Id) {
        Chat chat = chatService.getOrCreatePrivateChat(user1Id, user2Id);
        return ResponseEntity.ok(chat);
    }
}
