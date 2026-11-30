package com.example.moviebooking.movieservice.repository;

import com.example.moviebooking.movieservice.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeatRepository extends JpaRepository<Seat, Long> {
}