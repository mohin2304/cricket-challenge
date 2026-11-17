package com.mohin.cricketpredict.service;

import com.mohin.cricketpredict.model.Ball;
import com.mohin.cricketpredict.model.Prediction;
import com.mohin.cricketpredict.repository.PredictionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

// Scoring rules (S4, PDD 4.2): rule-based, so it can be checked by hand
@Service
public class ScoringService {

    @Autowired
    PredictionRepository predictionRepository;

    // what happened on this ball, as one of the 4 choices (PDD 4.2)
    public String outcomeOf(Ball ball) {
        // a wicket counts before runs
        if (ball.getWicket()) {
            return "WICKET";
        }
        if (ball.getRuns() == 0) {
            return "DOT";
        }
        // 1 to 3 runs, extras included
        if (ball.getRuns() <= 3) {
            return "RUNS";
        }
        // 4 or 6
        return "BOUNDARY";
    }

    // points for a correct prediction (PDD 4.2)
    public int pointsFor(String outcome) {
        if (outcome.equals("WICKET")) {
            return 5;
        }
        if (outcome.equals("BOUNDARY")) {
            return 3;
        }
        return 1; // DOT or RUNS
    }

    // score every prediction for a ball that has just closed
    public void scoreBall(Ball ball) {
        String outcome = outcomeOf(ball);
        List<Prediction> predictions = predictionRepository.findByBallId(ball.getId());

        for (Prediction prediction : predictions) {
            if (prediction.getChoice().equals(outcome)) {
                prediction.setPoints(pointsFor(outcome));   // right guess
            } else {
                prediction.setPoints(0);                    // wrong guess
            }
            predictionRepository.save(prediction);
        }
    }
}