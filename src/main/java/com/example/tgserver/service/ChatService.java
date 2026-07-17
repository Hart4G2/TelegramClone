package com.example.tgserver.service;

import com.example.tgserver.entity.Chat;
import com.example.tgserver.entity.Message;
import com.example.tgserver.entity.Participant;
import com.example.tgserver.entity.User;
import com.example.tgserver.repository.ChatRepository;
import com.example.tgserver.repository.MessageRepository;
import com.example.tgserver.repository.ParticipantRepository;
import com.example.tgserver.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatService {

    private final UserRepository userRepository;
    private final ChatRepository chatRepository;
    private final MessageRepository messageRepository;
    private final ParticipantRepository participantRepository;

    public ChatService(UserRepository userRepository, ChatRepository chatRepository,
                       MessageRepository messageRepository, ParticipantRepository participantRepository) {
        this.userRepository = userRepository;
        this.chatRepository = chatRepository;
        this.messageRepository = messageRepository;
        this.participantRepository = participantRepository;
    }

    @Transactional
    public Chat getOrCreatePrivateChat(Long user1Id, Long user2Id) {
        return chatRepository.findPrivateChat(user1Id, user2Id)
                .orElseGet(() -> {
                    User user1 = userRepository.findById(user1Id).orElseThrow();
                    User user2 = userRepository.findById(user2Id).orElseThrow();
                    Chat chat = new Chat();
                    chat = chatRepository.save(chat);
                    participantRepository.save(new Participant(chat, user1));
                    participantRepository.save(new Participant(chat, user2));
                    return chat;
                });
    }

    public List<Chat> getUserChats(Long userId) {
        return chatRepository.findAllByUserId(userId);
    }

    public Message saveMessage(Long chatId, Long senderId, String text) {
        Chat chat = chatRepository.findById(chatId).orElseThrow();
        User sender = userRepository.findById(senderId).orElseThrow();
        Message message = new Message(chat, sender, text);
        return messageRepository.save(message);
    }

    public List<Message> getChatMessages(Long chatId, Long userId) {
        if (!participantRepository.existsByChatIdAndUserId(chatId, userId)) {
            throw new RuntimeException("Access denied");
        }
        return messageRepository.findByChatIdOrderBySentAtAsc(chatId);
    }
}
