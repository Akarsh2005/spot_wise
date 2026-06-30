package com.spotwise.booking.controller;

import com.spotwise.booking.client.ProviderClient;
import com.spotwise.booking.client.UserClient;
import com.spotwise.booking.config.CustomUserDetails;
import com.spotwise.booking.dto.BookingCreateRequest;
import com.spotwise.booking.dto.ExtraCostRequest;
import com.spotwise.booking.dto.RatingRequest;
import com.spotwise.booking.entity.Booking;
import com.spotwise.booking.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private UserClient userClient;

    @Autowired
    private ProviderClient providerClient;

    @PostMapping("")
    public ResponseEntity<Map<String, Object>> createBooking(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody BookingCreateRequest request) {
        Booking booking = bookingService.createBooking(userDetails.getId(), request);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Booking requested successfully");
        response.put("booking", mapBookingToResponse(booking));

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/seeker")
    public ResponseEntity<Map<String, Object>> getSeekerBookings(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit) {

        Pageable pageable = PageRequest.of(page - 1, limit, Sort.by("createdAt").descending());
        Page<Booking> bookingPage = bookingService.getSeekerBookings(userDetails.getId(), status, pageable);

        List<Map<String, Object>> bookings = bookingPage.getContent().stream()
                .map(this::mapBookingToResponse)
                .collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("bookings", bookings);
        response.put("totalPages", bookingPage.getTotalPages());
        response.put("totalBookings", bookingPage.getTotalElements());
        response.put("currentPage", page);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/provider")
    public ResponseEntity<Map<String, Object>> getProviderBookings(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit) {

        Pageable pageable = PageRequest.of(page - 1, limit, Sort.by("createdAt").descending());
        Page<Booking> bookingPage = bookingService.getProviderBookings(userDetails.getId(), status, pageable);

        List<Map<String, Object>> bookings = bookingPage.getContent().stream()
                .map(this::mapBookingToResponse)
                .collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("bookings", bookings);
        response.put("totalPages", bookingPage.getTotalPages());
        response.put("totalBookings", bookingPage.getTotalElements());
        response.put("currentPage", page);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/accept")
    public ResponseEntity<Map<String, Object>> acceptBooking(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID id) {
        Booking booking = bookingService.acceptBooking(userDetails.getId(), id);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Booking accepted");
        response.put("booking", mapBookingToResponse(booking));

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<Map<String, Object>> cancelBooking(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID id) {
        Booking booking = bookingService.cancelBooking(userDetails.getId(), id);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Booking cancelled successfully");
        response.put("booking", mapBookingToResponse(booking));

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/extra-costs")
    public ResponseEntity<Map<String, Object>> addExtraCosts(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID id,
            @Valid @RequestBody ExtraCostRequest request) {
        Booking booking = bookingService.addExtraCosts(userDetails.getId(), id, request);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Invoicing updated. Booking status changed to Payment_Pending");
        response.put("booking", mapBookingToResponse(booking));

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/pay")
    public ResponseEntity<Map<String, Object>> payBooking(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID id) {
        Booking booking = bookingService.payBooking(userDetails.getId(), id);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Payment successful");
        response.put("booking", mapBookingToResponse(booking));

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/rate")
    public ResponseEntity<Map<String, Object>> submitRating(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID id,
            @Valid @RequestBody RatingRequest request) {
        Booking booking = bookingService.submitRating(userDetails.getId(), id, request);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Rating submitted successfully");
        response.put("booking", mapBookingToResponse(booking));

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getBookingDetails(@PathVariable UUID id) {
        Booking booking = bookingService.getBooking(id);
        return ResponseEntity.ok(mapBookingToResponse(booking));
    }

    private Map<String, Object> mapBookingToResponse(Booking b) {
        Map<String, Object> map = new HashMap<>();
        map.put("_id", b.getId().toString());
        map.put("id", b.getId().toString());
        map.put("serviceType", b.getServiceType());
        map.put("date", b.getDate().format(DateTimeFormatter.ISO_DATE_TIME));
        map.put("time", b.getTime());
        map.put("issueDescription", b.getIssueDescription());
        map.put("status", b.getStatus());
        map.put("hoursWorked", b.getHoursWorked());
        map.put("extraCosts", b.getExtraCosts());
        map.put("totalCost", b.getTotalCost());
        map.put("isPaid", b.isPaid());
        map.put("rating", b.getRating());
        map.put("review", b.getReview());

        // Resolve seeker details
        try {
            Map<String, Object> seeker = userClient.getSeekerById(b.getSeekerId());
            map.put("seeker", seeker);
        } catch (Exception e) {
            Map<String, Object> seeker = new HashMap<>();
            seeker.put("_id", b.getSeekerId().toString());
            seeker.put("userName", "Seeker User");
            map.put("seeker", seeker);
        }

        // Resolve provider details
        try {
            Map<String, Object> provider = providerClient.getProviderById(b.getProviderId());
            map.put("provider", provider);
        } catch (Exception e) {
            Map<String, Object> provider = new HashMap<>();
            provider.put("_id", b.getProviderId().toString());
            provider.put("name", "Service Provider");
            map.put("provider", provider);
        }

        map.put("extrasList", b.getExtrasList());

        return map;
    }
}
