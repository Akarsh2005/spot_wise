package com.spotwise.booking.service;

import com.spotwise.booking.client.NotificationClient;
import com.spotwise.booking.client.PaymentClient;
import com.spotwise.booking.client.ProviderClient;
import com.spotwise.booking.client.UserClient;
import com.spotwise.booking.dto.BookingCreateRequest;
import com.spotwise.booking.dto.ExtraCostRequest;
import com.spotwise.booking.dto.RatingRequest;
import com.spotwise.booking.entity.Booking;
import com.spotwise.booking.entity.BookingExtra;
import com.spotwise.booking.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserClient userClient;

    @Autowired
    private ProviderClient providerClient;

    @Autowired
    private PaymentClient paymentClient;

    @Autowired
    private NotificationClient notificationClient;

    @Autowired
    private KafkaProducerService kafkaProducerService;

    @Transactional
    public Booking createBooking(UUID seekerId, BookingCreateRequest request) {
        // Validate provider
        Map<String, Object> provider = providerClient.getProviderById(request.getProviderId());
        if (provider == null) {
            throw new IllegalArgumentException("Provider not found");
        }

        Booking booking = new Booking();
        booking.setSeekerId(seekerId);
        booking.setProviderId(request.getProviderId());
        booking.setServiceType(request.getServiceType());

        // Parse date
        LocalDateTime parsedDate = LocalDateTime.parse(request.getDate(), DateTimeFormatter.ISO_DATE_TIME);
        booking.setDate(parsedDate);
        booking.setTime(request.getTime());
        booking.setIssueDescription(request.getIssueDescription());
        booking.setStatus("Pending");

        booking = bookingRepository.save(booking);

        // Notify provider via Kafka
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("id", booking.getId().toString());
            data.put("seekerId", seekerId.toString());
            data.put("providerId", booking.getProviderId().toString());
            data.put("serviceType", booking.getServiceType());
            data.put("date", booking.getDate().toString());
            data.put("time", booking.getTime());
            data.put("status", booking.getStatus());
            data.put("eventType", "BOOKING_CREATED");

            kafkaProducerService.sendBookingEvent(data);
        } catch (Exception e) {
            // Fallback: log and proceed
        }

        return booking;
    }

    public Booking getBooking(UUID id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
    }

    public Page<Booking> getSeekerBookings(UUID seekerId, String status, Pageable pageable) {
        if (status != null && !status.trim().isEmpty()) {
            return bookingRepository.findBySeekerIdAndStatus(seekerId, status.trim(), pageable);
        }
        return bookingRepository.findBySeekerId(seekerId, pageable);
    }

    public Page<Booking> getProviderBookings(UUID providerId, String status, Pageable pageable) {
        if (status != null && !status.trim().isEmpty()) {
            return bookingRepository.findByProviderIdAndStatus(providerId, status.trim(), pageable);
        }
        return bookingRepository.findByProviderId(providerId, pageable);
    }

    @Transactional
    public Booking acceptBooking(UUID providerId, UUID bookingId) {
        Booking booking = getBooking(bookingId);
        if (!booking.getProviderId().equals(providerId)) {
            throw new SecurityException("Unauthorized action");
        }
        if (!"Pending".equalsIgnoreCase(booking.getStatus())) {
            throw new IllegalArgumentException("Booking is not pending");
        }

        booking.setStatus("Accepted");
        booking = bookingRepository.save(booking);

        // Initialize Chat in notification-service
        try {
            Map<String, Object> chatRequest = new HashMap<>();
            chatRequest.put("bookingId", booking.getId());
            chatRequest.put("seekerId", booking.getSeekerId());
            chatRequest.put("providerId", booking.getProviderId());
            notificationClient.initChat(chatRequest);
        } catch (Exception e) {
            // Fallback
        }

        // Notify seeker via Kafka
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("id", booking.getId().toString());
            data.put("seekerId", booking.getSeekerId().toString());
            data.put("providerId", booking.getProviderId().toString());
            data.put("status", booking.getStatus());
            data.put("eventType", "BOOKING_ACCEPTED");

            kafkaProducerService.sendBookingEvent(data);
        } catch (Exception e) {
            // Fallback
        }

        return booking;
    }

    @Transactional
    public Booking cancelBooking(UUID userId, UUID bookingId) {
        Booking booking = getBooking(bookingId);
        if (!booking.getSeekerId().equals(userId) && !booking.getProviderId().equals(userId)) {
            throw new SecurityException("Unauthorized action");
        }

        booking.setStatus("Cancelled");
        booking = bookingRepository.save(booking);

        // Notify other party via Kafka
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("id", booking.getId().toString());
            data.put("seekerId", booking.getSeekerId().toString());
            data.put("providerId", booking.getProviderId().toString());
            data.put("status", booking.getStatus());
            data.put("cancelledBy", userId.toString());
            data.put("eventType", "BOOKING_CANCELLED");

            kafkaProducerService.sendBookingEvent(data);
        } catch (Exception e) {
            // Fallback
        }

        return booking;
    }

    @Transactional
    @SuppressWarnings("unchecked")
    public Booking addExtraCosts(UUID providerId, UUID bookingId, ExtraCostRequest request) {
        Booking booking = getBooking(bookingId);
        if (!booking.getProviderId().equals(providerId)) {
            throw new SecurityException("Unauthorized action");
        }
        if (!"Accepted".equalsIgnoreCase(booking.getStatus())) {
            throw new IllegalArgumentException("Booking must be in Accepted status");
        }

        booking.setHoursWorked(request.getHoursWorked());
        booking.getExtrasList().clear();

        for (ExtraCostRequest.ExtraItem item : request.getExtras()) {
            booking.addExtra(new BookingExtra(item.getName(), item.getPrice()));
        }

        // Fetch pricing info from provider-service
        Map<String, Object> provider = providerClient.getProviderById(providerId);
        double serviceCharge = Double.parseDouble(provider.get("serviceCharge").toString());
        double hourlyRate = Double.parseDouble(provider.get("hourlyRate").toString());

        // Calculate cost using payment-service
        List<Map<String, Object>> extrasMapList = request.getExtras().stream().map(e -> {
            Map<String, Object> em = new HashMap<>();
            em.put("name", e.getName());
            em.put("price", e.getPrice());
            return em;
        }).collect(Collectors.toList());

        Map<String, Object> costRequest = new HashMap<>();
        costRequest.put("serviceCharge", serviceCharge);
        costRequest.put("hourlyRate", hourlyRate);
        costRequest.put("hoursWorked", request.getHoursWorked());
        costRequest.put("extras", extrasMapList);

        double totalCost = paymentClient.calculateTotalCost(costRequest);
        booking.setTotalCost(totalCost);

        double extraCostsTotal = request.getExtras().stream().mapToDouble(ExtraCostRequest.ExtraItem::getPrice).sum();
        booking.setExtraCosts(extraCostsTotal);

        booking.setStatus("Payment_Pending");
        booking = bookingRepository.save(booking);

        // Notify Seeker via Kafka
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("id", booking.getId().toString());
            data.put("seekerId", booking.getSeekerId().toString());
            data.put("providerId", booking.getProviderId().toString());
            data.put("status", booking.getStatus());
            data.put("totalCost", booking.getTotalCost());
            data.put("eventType", "PAYMENT_PENDING");

            kafkaProducerService.sendPaymentEvent(data);
        } catch (Exception e) {
            // Fallback
        }

        return booking;
    }

    @Transactional
    public Booking payBooking(UUID seekerId, UUID bookingId) {
        Booking booking = getBooking(bookingId);
        if (!booking.getSeekerId().equals(seekerId)) {
            throw new SecurityException("Unauthorized action");
        }
        if (!"Payment_Pending".equalsIgnoreCase(booking.getStatus())) {
            throw new IllegalArgumentException("No pending payments for this booking");
        }

        booking.setPaid(true);
        booking.setStatus("Completed");
        booking = bookingRepository.save(booking);

        // Notify Provider via Kafka
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("id", booking.getId().toString());
            data.put("seekerId", booking.getSeekerId().toString());
            data.put("providerId", booking.getProviderId().toString());
            data.put("status", booking.getStatus());
            data.put("eventType", "PAYMENT_COMPLETED");

            kafkaProducerService.sendPaymentEvent(data);
        } catch (Exception e) {
            // Fallback
        }

        return booking;
    }

    @Transactional
    public Booking submitRating(UUID seekerId, UUID bookingId, RatingRequest request) {
        Booking booking = getBooking(bookingId);
        if (!booking.getSeekerId().equals(seekerId)) {
            throw new SecurityException("Unauthorized action");
        }
        if (!"Completed".equalsIgnoreCase(booking.getStatus())) {
            throw new IllegalArgumentException("Booking must be completed before rating");
        }

        booking.setRating(request.getRating());
        booking.setReview(request.getReview());
        booking = bookingRepository.save(booking);

        // Submit review to provider-service
        try {
            Map<String, Object> reviewRequest = new HashMap<>();
            reviewRequest.put("providerId", booking.getProviderId());
            reviewRequest.put("seekerId", booking.getSeekerId());
            reviewRequest.put("bookingId", booking.getId());
            reviewRequest.put("rating", request.getRating());
            reviewRequest.put("review", request.getReview());

            providerClient.submitReview(reviewRequest);
        } catch (Exception e) {
            // Fallback
        }

        return booking;
    }
}
