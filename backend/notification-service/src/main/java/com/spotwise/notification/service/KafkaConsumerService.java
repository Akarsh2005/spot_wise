package com.spotwise.notification.service;

import com.spotwise.notification.socket.SocketManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
public class KafkaConsumerService {

    @Autowired
    private SocketManager socketManager;

    @KafkaListener(topics = "booking-events", groupId = "notification-group")
    public void consumeBookingEvent(Map<String, Object> eventData) {
        try {
            String eventType = (String) eventData.get("eventType");
            UUID providerId = UUID.fromString((String) eventData.get("providerId"));
            UUID seekerId = UUID.fromString((String) eventData.get("seekerId"));

            if ("BOOKING_CREATED".equalsIgnoreCase(eventType)) {
                socketManager.sendToUser(providerId, "new-booking", eventData);
            } else if ("BOOKING_ACCEPTED".equalsIgnoreCase(eventType)) {
                socketManager.sendToUser(seekerId, "booking_accepted", eventData);
            } else if ("BOOKING_CANCELLED".equalsIgnoreCase(eventType)) {
                socketManager.sendToUser(seekerId, "booking-cancelled", eventData);
                socketManager.sendToUser(providerId, "booking-cancelled", eventData);
            }
        } catch (Exception e) {
            // Fallback: log and ignore
        }
    }

    @KafkaListener(topics = "payment-events", groupId = "notification-group")
    public void consumePaymentEvent(Map<String, Object> eventData) {
        try {
            String eventType = (String) eventData.get("eventType");
            UUID seekerId = UUID.fromString((String) eventData.get("seekerId"));
            UUID providerId = UUID.fromString((String) eventData.get("providerId"));

            if ("PAYMENT_PENDING".equalsIgnoreCase(eventType)) {
                socketManager.sendToUser(seekerId, "booking_update", eventData);
            } else if ("PAYMENT_COMPLETED".equalsIgnoreCase(eventType)) {
                socketManager.sendToUser(providerId, "booking_update", eventData);
            }
        } catch (Exception e) {
            // Fallback: log and ignore
        }
    }
}
