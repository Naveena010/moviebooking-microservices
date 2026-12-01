package com.example.moviebooking.movieservice.service;

import com.example.moviebooking.movieservice.repository.ShowSeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class SeatLockScheduler {

    private final ShowSeatRepository showSeatRepository;

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void releaseExpiredLocks() {
        showSeatRepository.releaseExpiredLocks(LocalDateTime.now().minusMinutes(5));
    }
}