package com.example.moviebooking.movieservice.service;

import com.example.moviebooking.movieservice.entity.SeatStatus;
import com.example.moviebooking.movieservice.entity.ShowSeat;
import com.example.moviebooking.movieservice.exception.ResourceNotFoundException;
import com.example.moviebooking.movieservice.exception.SeatAlreadyBookedException;
import com.example.moviebooking.movieservice.exception.SeatLockedException;
import com.example.moviebooking.movieservice.repository.ShowSeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class SeatLockService {

    private static final int LOCK_MINUTES = 5;

    private final ShowSeatRepository showSeatRepository;

    @Transactional
    public String lockSeat(Long showSeatId, Long userId) {
        ShowSeat seat = showSeatRepository.findByIdForUpdate(showSeatId)
                .orElseThrow(() -> new ResourceNotFoundException("Seat not found"));

        if (seat.getStatus() == SeatStatus.BOOKED) {
            throw new SeatAlreadyBookedException("Seat already booked");
        }

        boolean lockedByOther = seat.getStatus() == SeatStatus.LOCKED
                && !seat.getLockedByUserId().equals(userId)
                && seat.getLockedAt().isAfter(LocalDateTime.now().minusMinutes(LOCK_MINUTES));

        if (lockedByOther) {
            throw new SeatLockedException("Seat locked by another user");
        }

        seat.setStatus(SeatStatus.LOCKED);
        seat.setLockedByUserId(userId);
        seat.setLockedAt(LocalDateTime.now());
        showSeatRepository.save(seat);

        return "Seat locked for " + LOCK_MINUTES + " minutes";
    }

    @Transactional
    public ShowSeat bookSeat(Long showSeatId, Long userId) {
        ShowSeat seat = showSeatRepository.findByIdForUpdate(showSeatId)
                .orElseThrow(() -> new ResourceNotFoundException("Seat not found"));

        // Retry by the same user after a timeout: already booked by them, so succeed again
        if (seat.getStatus() == SeatStatus.BOOKED && userId.equals(seat.getLockedByUserId())) {
            return seat;
        }

        if (seat.getStatus() != SeatStatus.LOCKED || !seat.getLockedByUserId().equals(userId)) {
            throw new SeatLockedException("Seat not locked by you");
        }

        seat.setStatus(SeatStatus.BOOKED);
        return showSeatRepository.save(seat);
    }

    @Transactional
    public void releaseSeat(Long showSeatId) {
        ShowSeat seat = showSeatRepository.findByIdForUpdate(showSeatId)
                .orElseThrow(() -> new ResourceNotFoundException("Seat not found"));

        seat.setStatus(SeatStatus.AVAILABLE);
        seat.setLockedByUserId(null);
        seat.setLockedAt(null);
        showSeatRepository.save(seat);
    }
}