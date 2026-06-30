package com.spotwise.payment.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/internal/payments")
public class InternalPaymentController {

    @PostMapping("/calculate")
    @SuppressWarnings("unchecked")
    public ResponseEntity<Double> calculateTotalCost(@RequestBody Map<String, Object> request) {
        double serviceCharge = Double.parseDouble(request.getOrDefault("serviceCharge", 0.0).toString());
        double hourlyRate = Double.parseDouble(request.getOrDefault("hourlyRate", 0.0).toString());
        double hoursWorked = Double.parseDouble(request.getOrDefault("hoursWorked", 0.0).toString());

        double extrasTotal = 0.0;
        if (request.containsKey("extras")) {
            List<Map<String, Object>> extras = (List<Map<String, Object>>) request.get("extras");
            for (Map<String, Object> extra : extras) {
                extrasTotal += Double.parseDouble(extra.getOrDefault("price", 0.0).toString());
            }
        }

        double totalCost = serviceCharge + (hourlyRate * hoursWorked) + extrasTotal;
        totalCost = Math.round(totalCost * 100.0) / 100.0;

        return ResponseEntity.ok(totalCost);
    }
}
