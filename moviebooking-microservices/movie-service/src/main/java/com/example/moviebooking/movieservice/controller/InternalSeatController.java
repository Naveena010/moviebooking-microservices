package com.example.moviebooking.movieservice.controller;

import com.example.moviebooking.movieservice.dto.SeatResponse;
import com.example.moviebooking.movieservice.mapper.SeatMapper;
import com.example.moviebooking.movieservice.service.SeatLockService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** Called only by booking-service. Not routed by the gateway. */
@RestController
@RequestMapping("/internal/show-seats")
@RequiredArgsConstructor
public class InternalSeatController {

    private final SeatLockService seatLockService;
    private final SeatMapper seatMapper;

    @PostMapping("/{id}/lock")
    public String lock(@PathVariable Long id, @RequestParam Long userId) {
        return seatLockService.lockSeat(id, userId);
    }

    @PostMapping("/{id}/book")
    public SeatResponse book(@PathVariable Long id, @RequestParam Long userId) {
        return seatMapper.toResponse(seatLockService.bookSeat(id, userId));
    }

    @PostMapping("/{id}/release")
    public void release(@PathVariable Long id) {
        seatLockService.releaseSeat(id);
    }
}