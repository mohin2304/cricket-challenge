
package com.mohin.cricketpredict.controller;

import com.mohin.cricketpredict.dto.CurrentBallResponse;
import com.mohin.cricketpredict.service.MatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

// Match web addresses (REST API with JSON, PDD 4.3)
@RestController
public class MatchController {

    @Autowired
    MatchService matchService;

    // the page asks this every 2 seconds (PDD 4.3)
    @GetMapping("/api/match/current")
    public CurrentBallResponse current() {
        return matchService.getCurrentBall();
    }

    // "Next ball" button: release the next ball of the match (S2, PDD 4.3)
    @PostMapping("/api/match/next-ball")
    public String nextBall() {
        return matchService.nextBall();
    }
}