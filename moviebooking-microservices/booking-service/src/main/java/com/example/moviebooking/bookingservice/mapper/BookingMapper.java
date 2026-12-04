package com.example.moviebooking.bookingservice.mapper;

import com.example.moviebooking.bookingservice.dto.BookingResponse;
import com.example.moviebooking.bookingservice.entity.Booking;
import org.springframework.stereotype.Component;

@Component
public class BookingMapper {

    public BookingResponse toResponse(Booking booking) {
        BookingResponse response = new BookingResponse();
        response.setBookingId(booking.getId());
        response.setShowSeatId(booking.getShowSeatId());
        response.setSeatNumber(booking.getSeatNumber());
        response.setStatus(booking.getStatus().name());
        response.setCreatedAt(booking.getCreatedAt());
        return response;
    }
}