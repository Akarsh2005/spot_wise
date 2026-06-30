package com.spotwise.notification.service;

import com.spotwise.notification.client.ProviderClient;
import com.spotwise.notification.client.UserClient;
import com.spotwise.notification.entity.Chat;
import com.spotwise.notification.entity.Message;
import com.spotwise.notification.repository.ChatRepository;
import com.spotwise.notification.repository.MessageRepository;
import com.spotwise.notification.socket.SocketManager;
import io.socket.socketio.server.SocketIoNamespace;
import io.socket.socketio.server.SocketIoServer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ChatService {

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private SocketIoServer socketIoServer;

    @Autowired
    private SocketManager socketManager;

    @Autowired
    private UserClient userClient;

    @Autowired
    private ProviderClient providerClient;

    @Transactional
    public Chat createChat(UUID bookingId, UUID seekerId, UUID providerId) {
        return chatRepository.findByBookingId(bookingId)
                .orElseGet(() -> {
                    Chat chat = new Chat();
                    chat.setBookingId(bookingId);
                    chat.setSeekerId(seekerId);
                    chat.setProviderId(providerId);
                    return chatRepository.save(chat);
                });
    }

    public Chat getChat(UUID chatId) {
        return chatRepository.findById(chatId)
                .orElseThrow(() -> new IllegalArgumentException("Chat session not found"));
    }

    public Chat getChatByBooking(UUID bookingId) {
        return chatRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Chat session not found"));
    }

    public List<Chat> getUserChats(UUID userId) {
        return chatRepository.findBySeekerIdOrProviderId(userId, userId);
    }

    @Transactional
    public Message sendMessage(UUID chatId, UUID senderId, String senderRole, String text) {
        Chat chat = getChat(chatId);
        if (!chat.getSeekerId().equals(senderId) && !chat.getProviderId().equals(senderId)) {
            throw new SecurityException("Unauthorized access to this chat session");
        }

        Message message = new Message();
        message.setChat(chat);
        message.setSenderId(senderId);
        message.setSenderRole(senderRole);
        message.setText(text);

        message = messageRepository.save(message);

        // Broadcast to chat room namespace via Socket.IO
        try {
            Map<String, Object> msgMap = new HashMap<>();
            msgMap.put("_id", message.getId().toString());
            msgMap.put("chatId", chatId.toString());
            msgMap.put("senderId", senderId.toString());
            msgMap.put("senderRole", senderRole);
            msgMap.put("text", text);
            msgMap.put("createdAt", message.getCreatedAt().toString());

            SocketIoNamespace namespace = socketIoServer.namespace("/");
            namespace.broadcast(chatId.toString(), "message", msgMap);
        } catch (Exception e) {
            // Log and ignore real-time broadcast failures
        }

        return message;
    }

    public List<Message> getChatMessages(UUID chatId, UUID userId) {
        Chat chat = getChat(chatId);
        if (!chat.getSeekerId().equals(userId) && !chat.getProviderId().equals(userId)) {
            throw new SecurityException("Unauthorized access to chat room");
        }
        return messageRepository.findByChatIdOrderByCreatedAtAsc(chatId);
    }
}
