package com.kirito.salonapp.dto;

import com.kirito.salonapp.entity.BookingStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BookingStatusUpdateRequest {

    @NotNull
    private BookingStatus status;
}
