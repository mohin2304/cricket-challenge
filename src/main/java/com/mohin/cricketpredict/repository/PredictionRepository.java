package com.mohin.cricketpredict.repository;

import com.mohin.cricketpredict.model.Prediction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Saves and finds predictions in MySQL
public interface PredictionRepository extends JpaRepository<Prediction, Long> {

    // this user's prediction for this ball (null if they haven't predicted yet)
    Prediction findByUserIdAndBallId(Long userId, Long ballId);

    // every prediction for this ball (to score them all when it closes)
    List<Prediction> findByBallId(Long ballId);

    // all of one user's predictions (to add up their points)
    List<Prediction> findByUserId(Long userId);
}