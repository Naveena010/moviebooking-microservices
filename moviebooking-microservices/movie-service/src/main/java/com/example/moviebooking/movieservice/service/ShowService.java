package com.example.moviebooking.movieservice.service;

import com.example.moviebooking.movieservice.entity.*;
import com.example.moviebooking.movieservice.exception.ResourceNotFoundException;
import com.example.moviebooking.movieservice.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ShowService {

    private final MovieRepository movieRepository;
    private final ShowRepository showRepository;
    private final SeatRepository seatRepository;
    private final ShowSeatRepository showSeatRepository;

    public Movie addMovie(Movie movie) {
        return movieRepository.save(movie);
    }

    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }

    public Show addShow(Show show) {
        return showRepository.save(show);
    }

    public List<Show> getAllShows() {
        return showRepository.findAll();
    }

    public Show getShowById(Long id) {
        return showRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Show not found"));
    }

    public List<ShowSeat> generateSeats(Long showId, List<String> seatNumbers, String screen) {
        Show show = getShowById(showId);
        List<ShowSeat> result = new java.util.ArrayList<>();

        for (String number : seatNumbers) {
            Seat seat = new Seat();
            seat.setSeatNumber(number);
            seat.setScreen(screen);
            seatRepository.save(seat);

            ShowSeat showSeat = new ShowSeat();
            showSeat.setShow(show);
            showSeat.setSeat(seat);
            showSeat.setStatus(SeatStatus.AVAILABLE);
            result.add(showSeatRepository.save(showSeat));
        }
        return result;
    }

    public List<ShowSeat> getSeatsForShow(Long showId) {
        return showSeatRepository.findByShowId(showId);
    }
}