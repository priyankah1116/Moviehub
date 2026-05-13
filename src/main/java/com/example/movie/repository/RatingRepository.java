package com.example.movie.repository;

import com.example.movie.entity.Movie;
import com.example.movie.entity.Rating;
import com.example.movie.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RatingRepository extends JpaRepository<Rating, Long> {
    Optional<Rating> findByUserAndMovie(User user, Movie movie);
    List<Rating> findByUser(User user);
    List<Rating> findByMovie(Movie movie);
}
