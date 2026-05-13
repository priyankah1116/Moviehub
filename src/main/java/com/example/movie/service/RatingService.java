package com.example.movie.service;

import com.example.movie.dto.RatingRequest;
import com.example.movie.entity.Movie;
import com.example.movie.entity.Rating;
import com.example.movie.entity.User;
import com.example.movie.repository.MovieRepository;
import com.example.movie.repository.RatingRepository;
import com.example.movie.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.security.Principal;
import java.util.List;

@Service
public class RatingService {

    private final RatingRepository ratingRepository;
    private final UserRepository userRepository;
    private final MovieRepository movieRepository;

    public RatingService(RatingRepository ratingRepository, UserRepository userRepository, MovieRepository movieRepository) {
        this.ratingRepository = ratingRepository;
        this.userRepository = userRepository;
        this.movieRepository = movieRepository;
    }

    public Rating rateMovie(Principal principal, RatingRequest request) {
        User user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new IllegalArgumentException("Movie not found"));

        Rating rating = ratingRepository.findByUserAndMovie(user, movie).orElseGet(Rating::new);
        rating.setUser(user);
        rating.setMovie(movie);
        rating.setStars(request.getStars());
        Rating saved = ratingRepository.save(rating);

        updateAvgRating(movie);
        return saved;
    }

    private void updateAvgRating(Movie movie) {
        List<Rating> ratings = ratingRepository.findByMovie(movie);
        double avg = ratings.stream().mapToInt(Rating::getStars).average().orElse(0.0);
        movie.setAvgRating(avg);
        movieRepository.save(movie);
    }
}
