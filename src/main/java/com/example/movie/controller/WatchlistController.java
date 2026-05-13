package com.example.movie.controller;

import com.example.movie.entity.WatchlistItem;
import com.example.movie.service.WatchlistService;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/watchlist")
public class WatchlistController {

    private final WatchlistService watchlistService;

    public WatchlistController(WatchlistService watchlistService) {
        this.watchlistService = watchlistService;
    }

    @GetMapping
    public List<WatchlistItem> getMyWatchlist(Principal principal) {
        return watchlistService.getMyWatchlist(principal);
    }

    @PostMapping("/{movieId}")
    public WatchlistItem add(@PathVariable Long movieId, Principal principal) {
        return watchlistService.add(principal, movieId);
    }

    @DeleteMapping("/{movieId}")
    public void remove(@PathVariable Long movieId, Principal principal) {
        watchlistService.remove(principal, movieId);
    }
}
