package com.example.moviebooking.movieservice.dto;

import lombok.Data;

import java.util.List;

@Data
public class GenerateSeatsRequest {
    private List<String> seatNumbers;
    private String screen;
}
