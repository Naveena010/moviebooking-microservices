package com.example.moviebooking.bookingservice.dto;

import lombok.Data;

@Data
public class SeatInfo {
    private Long showSeatId;
    private String seatNumber;
    private String status;
}