package com.spotwise.booking.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "notification-service", url = "http://localhost:8086")
public interface NotificationClient {

    @PostMapping("/internal/notifications/send")
    void sendNotification(@RequestBody Map<String, Object> request);

    @PostMapping("/internal/notifications/chats/init")
    Map<String, Object> initChat(@RequestBody Map<String, Object> request);
}
