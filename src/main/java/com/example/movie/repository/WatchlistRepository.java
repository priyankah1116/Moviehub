package com.example.movie.repository;

import com.example.movie.entity.Movie;
import com.example.movie.entity.User;
import com.example.movie.entity.WatchlistItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WatchlistRepository extends JpaRepository<WatchlistItem, Long> {
    List<WatchlistItem> findByUser(User user);
    Optional<WatchlistItem> findByUserAndMovie(User user, Movie movie);
}
