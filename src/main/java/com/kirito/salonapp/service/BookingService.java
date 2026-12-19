package com.kirito.salonapp.service;

import com.kirito.salonapp.dto.BookingRequest;
import com.kirito.salonapp.dto.BookingResponse;
import com.kirito.salonapp.entity.Booking;
import com.kirito.salonapp.entity.BookingStatus;
import com.kirito.salonapp.entity.ServiceItem;
import com.kirito.salonapp.entity.User;
import com.kirito.salonapp.exception.BadRequestException;
import com.kirito.salonapp.exception.ResourceNotFoundException;
import com.kirito.salonapp.repository.BookingRepository;
import com.kirito.salonapp.repository.ServiceItemRepository;
import com.kirito.salonapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final UserRepository userRepository;

    public BookingResponse createBooking(String requesterEmail, BookingRequest request) {
        User user = findUser(requesterEmail);

        ServiceItem service = serviceItemRepository.findById(request.getServiceId())
                .orElseThrow(() -> new ResourceNotFoundException("Service not found with id: " + request.getServiceId()));

        if (!Boolean.TRUE.equals(service.getIsActive())) {
            throw new BadRequestException("This service is not currently available for booking");
        }

        Booking booking = Booking.builder()
                .user(user)
                .service(service)
                .bookingDate(request.getBookingDate())
                .status(BookingStatus.PENDING)
                .build();

        return toResponse(bookingRepository.save(booking));
    }

    public List<BookingResponse> getMyBookings(String requesterEmail) {
        User user = findUser(requesterEmail);
        return bookingRepository.findByUserOrderByBookingDateDesc(user).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAllByOrderByBookingDateDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    public void cancelBooking(String requesterEmail, Long bookingId, boolean isAdmin) {
        Booking booking = findBooking(bookingId);

        if (!isAdmin && !booking.getUser().getEmail().equalsIgnoreCase(requesterEmail)) {
            throw new BadRequestException("You can only cancel your own bookings");
        }

        if (booking.getStatus() == BookingStatus.COMPLETED || booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BadRequestException("This booking can no longer be cancelled");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);
    }

    public BookingResponse updateStatus(Long bookingId, BookingStatus status) {
        Booking booking = findBooking(bookingId);
        booking.setStatus(status);
        return toResponse(bookingRepository.save(booking));
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Booking findBooking(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));
    }

    private BookingResponse toResponse(Booking booking) {
        return BookingResponse.builder()
                .id(booking.getId())
                .serviceId(booking.getService().getId())
                .serviceName(booking.getService().getName())
                .servicePrice(booking.getService().getPrice())
                .customerId(booking.getUser().getId())
                .customerName(booking.getUser().getName())
                .bookingDate(booking.getBookingDate())
                .status(booking.getStatus())
                .createdAt(booking.getCreatedAt())
                .build();
    }
}
