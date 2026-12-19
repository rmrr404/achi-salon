package com.kirito.salonapp.service;

import com.kirito.salonapp.dto.PaymentRequest;
import com.kirito.salonapp.dto.PaymentResponse;
import com.kirito.salonapp.entity.Booking;
import com.kirito.salonapp.entity.Payment;
import com.kirito.salonapp.entity.PaymentStatus;
import com.kirito.salonapp.exception.ResourceNotFoundException;
import com.kirito.salonapp.repository.BookingRepository;
import com.kirito.salonapp.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;

    public PaymentResponse recordPayment(PaymentRequest request) {
        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + request.getBookingId()));

        Payment payment = paymentRepository.findByBooking(booking).orElse(null);

        if (payment == null) {
            payment = Payment.builder()
                    .booking(booking)
                    .build();
        }

        payment.setAmount(request.getAmount());
        payment.setMethod(request.getMethod());
        payment.setReferenceNo(request.getReferenceNo());
        payment.setStatus(PaymentStatus.PAID);
        payment.setPaidAt(LocalDateTime.now());

        return toResponse(paymentRepository.save(payment));
    }

    public PaymentResponse getForBooking(Long bookingId) {
        Payment payment = paymentRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("No payment recorded for booking id: " + bookingId));
        return toResponse(payment);
    }

    private PaymentResponse toResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .bookingId(payment.getBooking().getId())
                .amount(payment.getAmount())
                .method(payment.getMethod())
                .status(payment.getStatus())
                .referenceNo(payment.getReferenceNo())
                .paidAt(payment.getPaidAt())
                .build();
    }
}
