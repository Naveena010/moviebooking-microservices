package com.example.moviebooking.bookingservice.controller;

import com.example.moviebooking.bookingservice.dto.BookingResponse;
import com.example.moviebooking.bookingservice.mapper.BookingMapper;
import com.example.moviebooking.bookingservice.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private static final String USER_ID = "X-User-Id";

    private final BookingService bookingService;
    private final BookingMapper bookingMapper;

    @PostMapping("/lock/{showSeatId}")
    public String lockSeat(@PathVariable Long showSeatId, @RequestHeader(USER_ID) Long userId) {
        return bookingService.lockSeat(showSeatId, userId);
    }

    @PostMapping("/confirm/{showSeatId}")
    public BookingResponse confirmBooking(@PathVariable Long showSeatId, @RequestHeader(USER_ID) Long userId) {
        return bookingMapper.toResponse(bookingService.confirmBooking(showSeatId, userId));
    }

    @PostMapping("/cancel/{bookingId}")
    public String cancelBooking(@PathVariable Long bookingId, @RequestHeader(USER_ID) Long userId) {
        bookingService.cancelBooking(bookingId, userId);
        return "Booking cancelled";
    }

    @GetMapping("/my")
    public List<BookingResponse> myBookings(@RequestHeader(USER_ID) Long userId) {
        return bookingService.getBookingsForUser(userId).stream()
                .map(bookingMapper::toResponse)
                .toList();
    }
}