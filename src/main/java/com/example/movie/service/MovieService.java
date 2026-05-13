package com.example.movie.service;

import com.example.movie.entity.Movie;
import com.example.movie.repository.MovieRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MovieService {

    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public List<Movie> getAll() {
        return movieRepository.findAll();
    }

    public List<Movie> search(String query, String genre) {
        if (query != null && !query.isBlank()) {
            return movieRepository.findByTitleContainingIgnoreCase(query);
        }
        if (genre != null && !genre.isBlank()) {
            return movieRepository.findByGenreIgnoreCase(genre);
        }
        return movieRepository.findAll();
    }

    public Movie add(Movie movie) {
        return movieRepository.save(movie);
    }

    public Movie update(Long id, Movie updated) {
        Movie movie = movieRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Movie not found"));
        movie.setTitle(updated.getTitle());
        movie.setGenre(updated.getGenre());
        movie.setDirector(updated.getDirector());
        movie.setCastNames(updated.getCastNames());
        movie.setKeywords(updated.getKeywords());
        movie.setReleaseYear(updated.getReleaseYear());
        return movieRepository.save(movie);
    }

    public void delete(Long id) {
        movieRepository.deleteById(id);
    }

    public Movie getById(Long id) {
        return movieRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Movie not found"));
    }
}
