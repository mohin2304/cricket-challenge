package com.mohin.cricketpredict;

import com.mohin.cricketpredict.dto.LeaderboardEntry;
import com.mohin.cricketpredict.model.Ball;
import com.mohin.cricketpredict.repository.BallRepository;
import com.mohin.cricketpredict.repository.PredictionRepository;
import com.mohin.cricketpredict.repository.UserRepository;
import com.mohin.cricketpredict.service.LeaderboardService;
import com.mohin.cricketpredict.service.MatchService;
import com.mohin.cricketpredict.service.PredictionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;

// S5: the leaderboard matches my hand-calculated totals after each ball (PDD 2.3)
// @Transactional undoes everything afterwards, so my real data isn't changed
@SpringBootTest
@Transactional
class LeaderboardTest {

    @Autowired MatchService matchService;
    @Autowired PredictionService predictionService;
    @Autowired LeaderboardService leaderboardService;
    @Autowired BallRepository ballRepository;
    @Autowired UserRepository userRepository;
    @Autowired PredictionRepository predictionRepository;

    @Test
    void leaderboardMatchesHandCalculatedTotalsAfterEachBall() {
        // start fresh: no predictions, every ball PENDING, then open ball 0.1
        predictionRepository.deleteAll();
        for (Ball ball : ballRepository.findAll()) {
            ball.setStatus("PENDING");
            ballRepository.save(ball);
        }
        matchService.nextBall();

        // after 0.1 (DOT)
        playBall();
        check("tester1", 1, 1);
        check("tester2", 0, 2);
        check("tester3", 0, 2);   // same points as tester2: shared rank

        // after 0.2 (DOT)
        playBall();
        check("tester1", 2, 1);
        check("tester2", 0, 2);
        check("tester3", 0, 2);

        // after 0.3 (DOT)
        playBall();
        check("tester1", 3, 1);
        check("tester2", 0, 2);
        check("tester3", 0, 2);

        // after 0.4 (a wide = RUNS)
        playBall();
        check("tester1", 3, 1);
        check("tester2", 1, 2);
        check("tester3", 0, 3);

        // after 0.5 (a wide = RUNS)
        playBall();
        check("tester1", 3, 1);
        check("tester2", 2, 2);
        check("tester3", 0, 3);
    }

    // the 3 testers predict on the open ball, then "Next ball" scores it
    private void playBall() {
        Ball open = ballRepository.findByMatchIdAndStatus(1L, "OPEN");
        predictionService.predict(userRepository.findByUsername("tester1").getId(), open.getId(), "DOT");
        predictionService.predict(userRepository.findByUsername("tester2").getId(), open.getId(), "RUNS");
        predictionService.predict(userRepository.findByUsername("tester3").getId(), open.getId(), "BOUNDARY");
        matchService.nextBall();
    }

    // find this user's row on the leaderboard and compare it with my hand calculation
    private void check(String username, int expectedPoints, int expectedRank) {
        for (LeaderboardEntry entry : leaderboardService.getLeaderboard()) {
            if (entry.getUsername().equals(username)) {
                assertEquals(expectedPoints, entry.getPoints());
                assertEquals(expectedRank, entry.getRank());
            }
        }
    }
}