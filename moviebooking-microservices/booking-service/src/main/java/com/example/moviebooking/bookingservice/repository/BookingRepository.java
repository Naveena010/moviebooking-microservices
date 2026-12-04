package com.example.moviebooking.bookingservice.repository;

import com.example.moviebooking.bookingservice.entity.Booking;
import com.example.moviebooking.bookingservice.entity.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserId(Long userId);
    Optional<Booking> findFirstByShowSeatIdAndUserIdAndStatus(Long showSeatId, Long userId, BookingStatus status);
}