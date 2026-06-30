package com.spotwise.booking.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class KafkaProducerService {

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public void sendBookingEvent(Map<String, Object> eventData) {
        kafkaTemplate.send("booking-events", eventData.get("id").toString(), eventData);
    }

    public void sendPaymentEvent(Map<String, Object> eventData) {
        kafkaTemplate.send("payment-events", eventData.get("id").toString(), eventData);
    }
}
