package com.mohin.cricketpredict.controller;

import com.mohin.cricketpredict.dto.LeaderboardEntry;
import com.mohin.cricketpredict.service.LeaderboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Leaderboard web address (S5, PDD 4.3): the page asks this every 2 seconds
@RestController
public class LeaderboardController {

    @Autowired
    LeaderboardService leaderboardService;

    @GetMapping("/api/leaderboard")
    public List<LeaderboardEntry> leaderboard() {
        return leaderboardService.getLeaderboard();
    }
}