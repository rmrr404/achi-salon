package com.kirito.salonapp.dto;

import com.kirito.salonapp.entity.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingResponse {
    private Long id;
    private Long serviceId;
    private String serviceName;
    private BigDecimal servicePrice;
    private Long customerId;
    private String customerName;
    private LocalDateTime bookingDate;
    private BookingStatus status;
    private LocalDateTime createdAt;
}
