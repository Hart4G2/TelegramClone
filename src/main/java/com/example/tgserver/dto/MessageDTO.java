package com.example.tgserver.dto;

public class MessageDTO {
    private Long id;
    private Long chatId;
    private Long senderId;
    private String text;
    private long timestamp;

    public MessageDTO(Long id, Long chatId, Long senderId, String text, long timestamp) {
        this.id = id;
        this.chatId = chatId;
        this.senderId = senderId;
        this.text = text;
        this.timestamp = timestamp;
    }

    public Long getId() { return id; }
    public Long getChatId() { return chatId; }
    public Long getSenderId() { return senderId; }
    public String getText() { return text; }
    public long getTimestamp() { return timestamp; }
}