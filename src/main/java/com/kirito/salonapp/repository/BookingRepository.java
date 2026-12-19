package com.kirito.salonapp.repository;

import com.kirito.salonapp.entity.Booking;
import com.kirito.salonapp.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserOrderByBookingDateDesc(User user);
    List<Booking> findAllByOrderByBookingDateDesc();
}
