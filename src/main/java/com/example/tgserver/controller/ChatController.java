package com.example.tgserver.controller;

import com.example.tgserver.dto.MessageDTO;
import com.example.tgserver.entity.Message;
import com.example.tgserver.service.ChatService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.time.ZoneOffset;

@Controller
public class ChatController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatController(ChatService chatService, SimpMessagingTemplate messagingTemplate) {
        this.chatService = chatService;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/chat.sendMessage")
    public void sendMessage(@Payload ChatMessagePayload payload, Principal principal) {
        Long senderId = payload.getSenderId();
        Long chatId = payload.getChatId();
        String text = payload.getText();

        System.out.println("Saving message: chatId=" + chatId + ", senderId=" + senderId + ", text=" + text);
        Message saved = chatService.saveMessage(chatId, senderId, text);
        System.out.println("Saved message id: " + saved.getId());

        MessageDTO dto = new MessageDTO(
                saved.getId(),
                chatId,
                senderId,
                text,
                saved.getSentAt().toInstant(ZoneOffset.UTC).toEpochMilli()
        );

        String destination = "/topic/chat." + chatId;
        messagingTemplate.convertAndSend(destination, dto);
    }

    public static class ChatMessagePayload {
        private Long chatId;
        private Long senderId;
        private String text;

        // геттеры и сеттеры
        public Long getChatId() { return chatId; }
        public void setChatId(Long chatId) { this.chatId = chatId; }
        public Long getSenderId() { return senderId; }
        public void setSenderId(Long senderId) { this.senderId = senderId; }
        public String getText() { return text; }
        public void setText(String text) { this.text = text; }
    }
}
