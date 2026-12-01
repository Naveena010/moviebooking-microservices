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

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final MovieClient movieClient;

    public String lockSeat(Long showSeatId, Long userId) {
        return movieClient.lockSeat(showSeatId, userId);
    }

    public Booking confirmBooking(Long showSeatId, Long userId) {
        // 1. movie-service checks the lock belongs to this user and marks the seat BOOKED
        SeatInfo seat = movieClient.bookSeat(showSeatId, userId);

        // 2. save the booking here. If that fails, undo step 1 (compensation).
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

    // @Transactional includes the remote call: if releasing the seat fails,
    // the status change rolls back, so booking and seat never disagree.
    @Transactional
    public void cancelBooking(Long bookingId, Long userId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (!booking.getUserId().equals(userId)) {
            throw new BookingAccessDeniedException("Not your booking");
        }

        // Guard (new): don't release a seat that may have been re-booked by someone else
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