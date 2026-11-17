package com.mohin.cricketpredict;

import com.mohin.cricketpredict.model.Ball;
import com.mohin.cricketpredict.model.Prediction;
import com.mohin.cricketpredict.repository.BallRepository;
import com.mohin.cricketpredict.repository.PredictionRepository;
import com.mohin.cricketpredict.repository.UserRepository;
import com.mohin.cricketpredict.service.MatchService;
import com.mohin.cricketpredict.service.PredictionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;

// S4: scores match my hand-checked answer sheet for every ball (PDD 2.3)
// @Transactional undoes everything afterwards, so my real data isn't changed
@SpringBootTest
@Transactional
class ScoringTest {

    @Autowired MatchService matchService;
    @Autowired PredictionService predictionService;
    @Autowired BallRepository ballRepository;
    @Autowired UserRepository userRepository;
    @Autowired PredictionRepository predictionRepository;

    @Test
    void scoresMatchTheHandCheckedAnswerSheet() {
        // start fresh: no predictions, every ball PENDING
        predictionRepository.deleteAll();
        for (Ball ball : ballRepository.findAll()) {
            ball.setStatus("PENDING");
            ballRepository.save(ball);
        }

        // four testers, each always guesses the same thing
        Long dotFan = userRepository.findByUsername("tester1").getId();
        Long runsFan = userRepository.findByUsername("tester2").getId();
        Long boundaryFan = userRepository.findByUsername("tester3").getId();
        Long wicketFan = userRepository.findByUsername("tester4").getId();

        // play all 64 balls: open a ball, everyone predicts, then the next click scores it
        for (int i = 1; i <= 64; i++) {
            matchService.nextBall();
            Ball open = ballRepository.findByMatchIdAndStatus(1L, "OPEN");
            predictionService.predict(dotFan, open.getId(), "DOT");
            predictionService.predict(runsFan, open.getId(), "RUNS");
            predictionService.predict(boundaryFan, open.getId(), "BOUNDARY");
            predictionService.predict(wicketFan, open.getId(), "WICKET");
        }
        matchService.nextBall(); // closes and scores the last ball

        // compare with my hand-checked answer sheet
        assertEquals(41, totalPoints(dotFan));       // 41 dot balls x 1
        assertEquals(10, totalPoints(runsFan));      // 10 runs balls x 1
        assertEquals(30, totalPoints(boundaryFan));  // 10 boundaries x 3
        assertEquals(15, totalPoints(wicketFan));    // 3 wickets x 5
    }

    // add up all the points of one user
    private int totalPoints(Long userId) {
        int total = 0;
        for (Prediction prediction : predictionRepository.findAll()) {
            if (prediction.getUserId().equals(userId)) {
                total = total + prediction.getPoints();
            }
        }
        return total;
    }
}