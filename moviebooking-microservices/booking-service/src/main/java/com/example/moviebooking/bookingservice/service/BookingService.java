package com.example.moviebooking.bookingservice.service;

import com.example.moviebooking.bookingservice.client.MovieClient;
import com.example.moviebooking.bookingservice.dto.SeatInfo;
import com.example.moviebooking.bookingservice.entity.Booking;
import com.example.moviebooking.bookingservice.entity.BookingStatus;
import com.example.moviebooking.bookingservice.exception.BookingAccessDeniedException;
import com.example.moviebooking.bookingservice.exception.ResourceNotFoundException;
import com.example.moviebooking.bookingservice.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final MovieClient movieClient;

    public String lockSeat(Long showSeatId, Long userId) {
        return movieClient.lockSeat(showSeatId, userId);
    }

    public Booking confirmBooking(Long showSeatId, Long userId) {
        // Already confirmed for this user? Return it (safe to retry)
        Optional<Booking> existing = bookingRepository
                .findFirstByShowSeatIdAndUserIdAndStatus(showSeatId, userId, BookingStatus.CONFIRMED);
        if (existing.isPresent()) {
            return existing.get();
        }

        SeatInfo seat = movieClient.bookSeat(showSeatId, userId);

        try {
            Booking booking = new Booking();
            booking.setUserId(userId);
            booking.setShowSeatId(showSeatId);
            booking.setSeatNumber(seat.getSeatNumber());
            booking.setStatus(BookingStatus.CONFIRMED);
            booking.setCreatedAt(LocalDateTime.now());
            return bookingRepository.save(booking);
        } catch (RuntimeException e) {
            movieClient.releaseSeat(showSeatId);
            throw e;
        }
    }


    @Transactional
    public void cancelBooking(Long bookingId, Long userId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (!booking.getUserId().equals(userId)) {
            throw new BookingAccessDeniedException("Not your booking");
        }


        if (booking.getStatus() == BookingStatus.CANCELLED) {
            return;
        }

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);
        movieClient.releaseSeat(booking.getShowSeatId());
    }

    public List<Booking> getBookingsForUser(Long userId) {
        return bookingRepository.findByUserId(userId);
    }
}