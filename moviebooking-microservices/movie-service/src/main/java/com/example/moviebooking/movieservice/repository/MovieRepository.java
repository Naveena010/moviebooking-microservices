package com.example.moviebooking.movieservice.repository;

import com.example.moviebooking.movieservice.entity.Movie;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovieRepository extends JpaRepository<Movie, Long> {
}