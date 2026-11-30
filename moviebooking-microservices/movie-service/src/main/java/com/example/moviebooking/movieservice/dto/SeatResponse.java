package com.example.moviebooking.movieservice.dto;

import lombok.Data;

@Data
public class SeatResponse {
    private Long showSeatId;
    private String seatNumber;
    private String status;
}