package com.example.moviebooking.movieservice.controller;

import com.example.moviebooking.movieservice.dto.SeatResponse;
import com.example.moviebooking.movieservice.entity.Movie;
import com.example.moviebooking.movieservice.entity.Show;
import com.example.moviebooking.movieservice.mapper.SeatMapper;
import com.example.moviebooking.movieservice.service.ShowService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ShowController {

    private final ShowService showService;
    private final SeatMapper seatMapper;

    @GetMapping("/movies")
    public List<Movie> getMovies() {
        return showService.getAllMovies();
    }

    @GetMapping("/shows")
    public List<Show> getShows() {
        return showService.getAllShows();
    }

    @GetMapping("/shows/{id}")
    public Show getShow(@PathVariable Long id) {
        return showService.getShowById(id);
    }

    @GetMapping("/shows/{id}/seats")
    public List<SeatResponse> getSeats(@PathVariable Long id) {
        return showService.getSeatsForShow(id).stream()
                .map(seatMapper::toResponse)
                .toList();
    }
}