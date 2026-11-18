package com.mohin.cricketpredict;

import com.mohin.cricketpredict.dto.LeaderboardEntry;
import com.mohin.cricketpredict.model.Ball;
import com.mohin.cricketpredict.model.Match;
import com.mohin.cricketpredict.model.Prediction;
import com.mohin.cricketpredict.model.User;
import com.mohin.cricketpredict.repository.BallRepository;
import com.mohin.cricketpredict.repository.MatchRepository;
import com.mohin.cricketpredict.repository.PredictionRepository;
import com.mohin.cricketpredict.repository.UserRepository;
import com.mohin.cricketpredict.service.LeaderboardService;
import com.mohin.cricketpredict.service.MatchService;
import com.mohin.cricketpredict.service.PredictionService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

// S6: 50 simulated users predict at the same moment "Next ball" is pressed (PDD 2.3, RQ2)
// NOT @Transactional: each of the 50 users needs their own real transaction,
// so this test saves real data and cleans up after itself
@SpringBootTest
class ConcurrencyTest {

    @Autowired MatchService matchService;
    @Autowired PredictionService predictionService;
    @Autowired LeaderboardService leaderboardService;
    @Autowired BallRepository ballRepository;
    @Autowired MatchRepository matchRepository;
    @Autowired UserRepository userRepository;
    @Autowired PredictionRepository predictionRepository;

    List<User> simUsers = new ArrayList<>();

    // before each run: fresh match, ball 0.1 open (a DOT ball), and 50 simulated users
    @BeforeEach
    void setUp() {
        predictionRepository.deleteAll();
        for (Ball ball : ballRepository.findAll()) {
            ball.setStatus("PENDING");
            ballRepository.save(ball);
        }
        matchService.nextBall();
        for (int i = 1; i <= 50; i++) {
            User user = new User();
            user.setUsername("sim" + i);
            user.setPasswordHash("not-used");   // they never log in
            simUsers.add(userRepository.save(user));
        }
    }

    // after each run: remove the test data and reset the match
    @AfterEach
    void cleanUp() {
        predictionRepository.deleteAll();
        userRepository.deleteAll(simUsers);
        simUsers.clear();
        for (Ball ball : ballRepository.findAll()) {
            ball.setStatus("PENDING");
            ballRepository.save(ball);
        }
        Match match = matchRepository.findById(1L).orElse(null);
        match.setStatus("PENDING");
        matchRepository.save(match);
    }

    // run it 10 times: a race can win or lose by luck, so one pass is not enough
    @RepeatedTest(10)
    void fiftyUsersPredictWhileTheBallIsReleased() throws Exception {
        Long ballId = ballRepository.findByMatchIdAndStatus(1L, "OPEN").getId();
        ConcurrentHashMap<String, Boolean> accepted = new ConcurrentHashMap<>();   // who was told "saved"
        List<String> errors = Collections.synchronizedList(new ArrayList<>());     // any crash

        ExecutorService pool = Executors.newFixedThreadPool(101);   // 101 things running at once
        CountDownLatch startGun = new CountDownLatch(1);            // everyone waits for the start gun

        // 50 users, each taps DOT twice (a double tap) at the same moment
        for (User user : simUsers) {
            for (int tap = 1; tap <= 2; tap++) {
                pool.submit(() -> {
                    try {
                        startGun.await();
                        String error = predictionService.predict(user.getId(), ballId, "DOT");
                        if (error == null) {
                            accepted.put(user.getUsername(), true);
                        }
                    } catch (Exception e) {
                        errors.add(e.toString());
                    }
                    return null;
                });
            }
        }

        // ...and at (almost) the same moment, "Next ball" is pressed
        pool.submit(() -> {
            try {
                startGun.await();
                matchService.nextBall();
            } catch (Exception e) {
                errors.add(e.toString());
            }
            return null;
        });

        startGun.countDown();                           // everyone go!
        pool.shutdown();
        pool.awaitTermination(60, TimeUnit.SECONDS);    // wait for all 101 to finish

        List<Prediction> saved = predictionRepository.findByBallId(ballId);
        System.out.println("ACCEPTED=" + accepted.size() + " SAVED=" + saved.size() + " ERRORS=" + errors);

        // nothing crashed
        assertEquals(0, errors.size());

        // 1. exactly once: one saved row per accepted user, even with double taps
        assertEquals(accepted.size(), saved.size());

        // 2. none accepted after the ball: every saved prediction was scored when the ball closed
        //    (ball 0.1 is a DOT, so every DOT prediction must have 1 point)
        for (Prediction prediction : saved) {
            assertEquals(1, prediction.getPoints());
        }

        // 3. leaderboard matches the hand calculation: accepted users have 1 point, the rest 0
        for (LeaderboardEntry entry : leaderboardService.getLeaderboard()) {
            if (entry.getUsername().startsWith("sim")) {
                int expected = accepted.containsKey(entry.getUsername()) ? 1 : 0;
                assertEquals(expected, entry.getPoints());
            }
        }
    }
}