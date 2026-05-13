package com.example.movie.controller;

import com.example.movie.dto.RatingRequest;
import com.example.movie.entity.Rating;
import com.example.movie.service.RatingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/ratings")
public class RatingController {

    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @PostMapping
    public Rating rate(@Valid @RequestBody RatingRequest request, Principal principal) {
        return ratingService.rateMovie(principal, request);
    }
}
