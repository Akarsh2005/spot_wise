package com.spotwise.notification.controller;

import com.spotwise.notification.entity.Chat;
import com.spotwise.notification.service.ChatService;
import com.spotwise.notification.socket.SocketManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/internal/notifications")
public class InternalNotificationController {

    @Autowired
    private ChatService chatService;

    @Autowired
    private SocketManager socketManager;

    @PostMapping("/send")
    public ResponseEntity<Void> sendNotification(@RequestBody Map<String, Object> request) {
        UUID userId = UUID.fromString(request.get("userId").toString());
        String event = request.get("event").toString();
        Object data = request.get("data");

        socketManager.sendToUser(userId, event, data);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/chats/init")
    public ResponseEntity<Map<String, Object>> initChat(@RequestBody Map<String, Object> request) {
        UUID bookingId = UUID.fromString(request.get("bookingId").toString());
        UUID seekerId = UUID.fromString(request.get("seekerId").toString());
        UUID providerId = UUID.fromString(request.get("providerId").toString());

        Chat chat = chatService.createChat(bookingId, seekerId, providerId);

        Map<String, Object> response = new HashMap<>();
        response.put("id", chat.getId().toString());
        response.put("bookingId", chat.getBookingId().toString());
        response.put("seekerId", chat.getSeekerId().toString());
        response.put("providerId", chat.getProviderId().toString());

        return ResponseEntity.ok(response);
    }
}
