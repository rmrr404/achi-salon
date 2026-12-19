package com.kirito.salonapp.controller;

import com.kirito.salonapp.dto.PaymentRequest;
import com.kirito.salonapp.dto.PaymentResponse;
import com.kirito.salonapp.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/payments")
@RequiredArgsConstructor
public class AdminPaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<PaymentResponse> recordPayment(@Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(paymentService.recordPayment(request));
    }

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<PaymentResponse> getForBooking(@PathVariable Long bookingId) {
        return ResponseEntity.ok(paymentService.getForBooking(bookingId));
    }
}
