package com.example.movie.service;

import com.example.movie.entity.Movie;
import com.example.movie.entity.Rating;
import com.example.movie.entity.User;
import com.example.movie.repository.MovieRepository;
import com.example.movie.repository.RatingRepository;
import com.example.movie.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.security.Principal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendationService {

    private final UserRepository userRepository;
    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;

    public RecommendationService(UserRepository userRepository, MovieRepository movieRepository, RatingRepository ratingRepository) {
        this.userRepository = userRepository;
        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
    }

    public List<Movie> recommendForUser(Principal principal) {
        User currentUser = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        List<Rating> myRatings = ratingRepository.findByUser(currentUser);
        Set<Long> seenMovieIds = myRatings.stream().map(r -> r.getMovie().getId()).collect(Collectors.toSet());
        List<Movie> candidates = movieRepository.findAll().stream()
                .filter(m -> !seenMovieIds.contains(m.getId()))
                .toList();

        Set<String> preferredGenres = myRatings.stream()
                .filter(r -> r.getStars() >= 4)
                .map(r -> Optional.ofNullable(r.getMovie().getGenre()).orElse(""))
                .collect(Collectors.toSet());

        Map<Long, Double> collaborativeScore = buildCollaborativeScores(currentUser, seenMovieIds);

        return candidates.stream()
                .sorted(Comparator.comparingDouble(m -> -finalScore(m, preferredGenres, collaborativeScore)))
                .limit(10)
                .toList();
    }

    private double finalScore(Movie movie, Set<String> preferredGenres, Map<Long, Double> collaborativeScore) {
        double contentScore = 0.0;
        if (movie.getGenre() != null && preferredGenres.contains(movie.getGenre())) {
            contentScore += 1.0;
        }
        contentScore += movie.getAvgRating() / 5.0;

        double collab = collaborativeScore.getOrDefault(movie.getId(), 0.0);
        return 0.6 * contentScore + 0.4 * collab;
    }

    private Map<Long, Double> buildCollaborativeScores(User currentUser, Set<Long> seenMovieIds) {
        List<Rating> allRatings = ratingRepository.findAll();
        Map<User, List<Rating>> byUser = allRatings.stream().collect(Collectors.groupingBy(Rating::getUser));

        List<Rating> myRatings = byUser.getOrDefault(currentUser, List.of());
        Map<Long, Integer> myMap = myRatings.stream()
                .collect(Collectors.toMap(r -> r.getMovie().getId(), Rating::getStars));

        Map<Long, Double> scores = new HashMap<>();
        for (Map.Entry<User, List<Rating>> entry : byUser.entrySet()) {
            if (entry.getKey().getId().equals(currentUser.getId())) {
                continue;
            }
            double similarity = similarity(myMap, entry.getValue());
            if (similarity <= 0) {
                continue;
            }
            for (Rating rating : entry.getValue()) {
                Long movieId = rating.getMovie().getId();
                if (seenMovieIds.contains(movieId)) {
                    continue;
                }
                scores.merge(movieId, similarity * rating.getStars(), Double::sum);
            }
        }
        return scores;
    }

    private double similarity(Map<Long, Integer> currentUserRatings, List<Rating> otherUserRatings) {
        Map<Long, Integer> otherMap = otherUserRatings.stream()
                .collect(Collectors.toMap(r -> r.getMovie().getId(), Rating::getStars));
        Set<Long> common = new HashSet<>(currentUserRatings.keySet());
        common.retainAll(otherMap.keySet());
        if (common.isEmpty()) {
            return 0.0;
        }
        double matches = 0;
        for (Long movieId : common) {
            int diff = Math.abs(currentUserRatings.get(movieId) - otherMap.get(movieId));
            matches += (5 - diff) / 5.0;
        }
        return matches / common.size();
    }
}
