package com.example.movie.controller;

import com.example.movie.service.OmdbService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/omdb")
public class OmdbController {

    private final OmdbService omdbService;

    public OmdbController(OmdbService omdbService) {
        this.omdbService = omdbService;
    }

    @GetMapping("/search")
    public Map<String, Object> search(@RequestParam String title) {
        return omdbService.searchByTitle(title);
    }

    @GetMapping("/movie")
    public Map<String, Object> movie(@RequestParam String imdbId) {
        return omdbService.getByImdbId(imdbId);
    }
}
