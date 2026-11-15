package com.mohin.cricketpredict;

import com.mohin.cricketpredict.model.Ball;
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
import static org.junit.jupiter.api.Assertions.assertNull;

// S3: predictions made in time are saved; late ones are rejected (PDD 2.3)
// @Transactional undoes everything afterwards, so my real data isn't changed
@SpringBootTest
@Transactional
class PredictionTest {

    @Autowired PredictionService predictionService;
    @Autowired MatchService matchService;
    @Autowired BallRepository ballRepository;
    @Autowired UserRepository userRepository;
    @Autowired PredictionRepository predictionRepository;

    @Test
    void inTimeIsSavedAndLateIsRejected() {
        // start fresh: all balls PENDING, then open ball 1
        for (Ball ball : ballRepository.findAll()) {
            ball.setStatus("PENDING");
            ballRepository.save(ball);
        }
        matchService.nextBall();
        Ball open = ballRepository.findByMatchIdAndStatus(1L, "OPEN");
        Long userId = userRepository.findByUsername("tester2").getId();

        // in time: saved (null = no problem)
        assertNull(predictionService.predict(userId, open.getId(), "WICKET"));

        // change of mind while still open: the same prediction is updated (PDD 4.2)
        assertNull(predictionService.predict(userId, open.getId(), "DOT"));
        assertEquals("DOT", predictionRepository.findByUserIdAndBallId(userId, open.getId()).getChoice());

        // the ball is released
        matchService.nextBall();

        // late: rejected, and the saved prediction did not change
        assertEquals("Too late: predictions for this ball are closed",
                predictionService.predict(userId, open.getId(), "BOUNDARY"));
        assertEquals("DOT", predictionRepository.findByUserIdAndBallId(userId, open.getId()).getChoice());
    }
}