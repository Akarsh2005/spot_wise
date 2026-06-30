package com.spotwise.notification.controller;

import com.spotwise.notification.config.CustomUserDetails;
import com.spotwise.notification.entity.Message;
import com.spotwise.notification.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    @Autowired
    private ChatService chatService;

    @GetMapping("/{chatId}")
    public ResponseEntity<List<Map<String, Object>>> getChatMessages(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID chatId) {
        
        List<Message> messages = chatService.getChatMessages(chatId, userDetails.getId());

        List<Map<String, Object>> response = messages.stream().map(m -> {
            Map<String, Object> map = new HashMap<>();
            map.put("_id", m.getId().toString());
            map.put("chatId", chatId.toString());
            map.put("senderId", m.getSenderId().toString());
            map.put("senderRole", m.getSenderRole());
            map.put("text", m.getText());
            map.put("createdAt", m.getCreatedAt().toString());
            return map;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    @PostMapping("")
    public ResponseEntity<Map<String, Object>> sendMessage(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody Map<String, String> body) {
        
        UUID chatId = UUID.fromString(body.get("chatId"));
        String text = body.get("text");

        Message message = chatService.sendMessage(chatId, userDetails.getId(), userDetails.getRole(), text);

        Map<String, Object> map = new HashMap<>();
        map.put("_id", message.getId().toString());
        map.put("chatId", chatId.toString());
        map.put("senderId", userDetails.getId().toString());
        map.put("senderRole", userDetails.getRole());
        map.put("text", text);
        map.put("createdAt", message.getCreatedAt().toString());

        return ResponseEntity.status(HttpStatus.CREATED).body(map);
    }
}
