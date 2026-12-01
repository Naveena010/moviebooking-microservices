package com.example.moviebooking.bookingservice.client;

import com.example.moviebooking.bookingservice.dto.SeatInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "movie-service")
public interface MovieClient {

    @PostMapping("/internal/show-seats/{id}/lock")
    String lockSeat(@PathVariable("id") Long showSeatId, @RequestParam("userId") Long userId);

    @PostMapping("/internal/show-seats/{id}/book")
    SeatInfo bookSeat(@PathVariable("id") Long showSeatId, @RequestParam("userId") Long userId);

    @PostMapping("/internal/show-seats/{id}/release")
    void releaseSeat(@PathVariable("id") Long showSeatId);
}