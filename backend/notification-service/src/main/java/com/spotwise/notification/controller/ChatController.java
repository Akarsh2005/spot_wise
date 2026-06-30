package com.spotwise.notification.controller;

import com.spotwise.notification.client.ProviderClient;
import com.spotwise.notification.client.UserClient;
import com.spotwise.notification.config.CustomUserDetails;
import com.spotwise.notification.entity.Chat;
import com.spotwise.notification.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chats")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @Autowired
    private UserClient userClient;

    @Autowired
    private ProviderClient providerClient;

    @GetMapping("")
    public ResponseEntity<List<Map<String, Object>>> getUserChats(@AuthenticationPrincipal CustomUserDetails userDetails) {
        List<Chat> chats = chatService.getUserChats(userDetails.getId());

        List<Map<String, Object>> response = chats.stream().map(c -> {
            Map<String, Object> map = new HashMap<>();
            map.put("_id", c.getId().toString());
            map.put("id", c.getId().toString());
            map.put("bookingId", c.getBookingId().toString());
            map.put("seekerId", c.getSeekerId().toString());
            map.put("providerId", c.getProviderId().toString());
            map.put("createdAt", c.getCreatedAt().format(DateTimeFormatter.ISO_DATE_TIME));

            Map<String, Object> otherUser = new HashMap<>();
            if ("seeker".equalsIgnoreCase(userDetails.getRole())) {
                try {
                    Map<String, Object> provider = providerClient.getProviderById(c.getProviderId());
                    otherUser.put("_id", c.getProviderId().toString());
                    otherUser.put("name", provider.get("name"));
                    otherUser.put("email", provider.get("email"));
                    otherUser.put("contactNumber", provider.get("contactNumber"));
                    otherUser.put("role", "provider");
                } catch (Exception e) {
                    otherUser.put("_id", c.getProviderId().toString());
                    otherUser.put("name", "Service Provider");
                    otherUser.put("role", "provider");
                }
            } else {
                try {
                    Map<String, Object> seeker = userClient.getSeekerById(c.getSeekerId());
                    otherUser.put("_id", c.getSeekerId().toString());
                    otherUser.put("name", seeker.get("userName"));
                    otherUser.put("email", seeker.get("email"));
                    otherUser.put("contactNumber", seeker.get("contactNumber"));
                    otherUser.put("role", "seeker");
                } catch (Exception e) {
                    otherUser.put("_id", c.getSeekerId().toString());
                    otherUser.put("name", "Seeker User");
                    otherUser.put("role", "seeker");
                }
            }
            map.put("otherUser", otherUser);

            return map;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }
}
