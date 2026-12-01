package com.example.moviebooking.bookingservice.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BookingResponse {
    private Long bookingId;
    private Long showSeatId;
    private String seatNumber;
    private String status;
    private LocalDateTime createdAt;
}