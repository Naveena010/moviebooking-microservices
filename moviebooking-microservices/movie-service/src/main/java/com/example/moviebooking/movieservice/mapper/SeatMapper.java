package com.example.moviebooking.movieservice.mapper;

import com.example.moviebooking.movieservice.dto.SeatResponse;
import com.example.moviebooking.movieservice.entity.ShowSeat;
import org.springframework.stereotype.Component;

@Component
public class SeatMapper {

    public SeatResponse toResponse(ShowSeat showSeat) {
        SeatResponse response = new SeatResponse();
        response.setShowSeatId(showSeat.getId());
        response.setSeatNumber(showSeat.getSeat().getSeatNumber());
        response.setStatus(showSeat.getStatus().name());
        return response;
    }
}