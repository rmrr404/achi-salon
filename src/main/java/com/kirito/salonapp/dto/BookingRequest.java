package com.kirito.salonapp.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BookingRequest {

    @NotNull
    private Long serviceId;

    @NotNull
    @Future(message = "Booking date must be in the future")
    private LocalDateTime bookingDate;
}
