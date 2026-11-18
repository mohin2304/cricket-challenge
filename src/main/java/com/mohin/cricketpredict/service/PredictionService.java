package com.mohin.cricketpredict.service;

import com.mohin.cricketpredict.model.Ball;
import com.mohin.cricketpredict.model.Prediction;
import com.mohin.cricketpredict.repository.BallRepository;
import com.mohin.cricketpredict.repository.PredictionRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

// The prediction rules (S3, PDD 4.2)
@Service
public class PredictionService {

    @Autowired
    BallRepository ballRepository;

    @Autowired
    PredictionRepository predictionRepository;

    @Transactional

    // gives back null if the prediction was saved, or the reason it was rejected
    public String predict(Long userId, Long ballId, String choice) {

        // 1. only the 4 choices are allowed (PDD 4.2)
        if (!("DOT".equals(choice) || "RUNS".equals(choice)
                || "BOUNDARY".equals(choice) || "WICKET".equals(choice))) {
            return "Choice must be DOT, RUNS, BOUNDARY or WICKET";
        }

        // 2. the ball must exist and still be OPEN, otherwise it's too late (S3)
        if (ballId == null) {
            return "Which ball? ballId is missing";
        }
        Ball ball = ballRepository.findLockedById(ballId);
        if (ball == null || !ball.getStatus().equals("OPEN")) {
            return "Too late: predictions for this ball are closed";
        }

        // 3. one prediction per user per ball: change the old one, or make a new one (PDD 4.2)
        Prediction prediction = predictionRepository.findByUserIdAndBallId(userId, ballId);
        if (prediction == null) {
            prediction = new Prediction();
            prediction.setUserId(userId);
            prediction.setBallId(ballId);
        }
        prediction.setChoice(choice);
        predictionRepository.save(prediction);

        return null; // null = no problem, it was saved
    }
}