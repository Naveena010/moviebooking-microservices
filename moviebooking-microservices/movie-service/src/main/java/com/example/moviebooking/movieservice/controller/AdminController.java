package com.example.moviebooking.movieservice.controller;

import com.example.moviebooking.movieservice.dto.GenerateSeatsRequest;
import com.example.moviebooking.movieservice.entity.Movie;
import com.example.moviebooking.movieservice.entity.Show;
import com.example.moviebooking.movieservice.entity.ShowSeat;
import com.example.moviebooking.movieservice.service.ShowService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** ADMIN role is enforced by the api-gateway for everything under /api/admin/**. */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final ShowService showService;

    @PostMapping("/movies")
    public Movie addMovie(@RequestBody Movie movie) {
        return showService.addMovie(movie);
    }

    @PostMapping("/shows")
    public Show addShow(@RequestBody Show show) {
        return showService.addShow(show);
    }

    @PostMapping("/shows/{id}/seats")
    public List<ShowSeat> generateSeats(@PathVariable Long id, @RequestBody GenerateSeatsRequest body) {
        return showService.generateSeats(id, body.getSeatNumbers(), body.getScreen());
    }
}
