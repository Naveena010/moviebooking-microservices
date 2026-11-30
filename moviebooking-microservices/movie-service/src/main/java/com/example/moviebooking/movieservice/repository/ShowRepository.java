package com.example.moviebooking.movieservice.repository;

import com.example.moviebooking.movieservice.entity.Show;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShowRepository extends JpaRepository<Show, Long> {
}