package com.mohin.cricketpredict.controller;

import com.mohin.cricketpredict.dto.PredictionRequest;
import com.mohin.cricketpredict.service.PredictionService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

// Prediction web address (PDD 4.3: predictions are sent with POST)
@RestController
public class PredictionController {

    @Autowired
    PredictionService predictionService;

    @PostMapping("/api/predictions")
    public ResponseEntity<String> predict(@RequestBody PredictionRequest request, HttpSession session) {

        // who is predicting? the login saved it in the session
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body("Please log in first");
        }

        // the service checks the rules; null means it was saved
        String error = predictionService.predict(userId, request.getBallId(), request.getChoice());
        if (error != null) {
            return ResponseEntity.status(400).body(error);
        }
        return ResponseEntity.ok("Prediction saved: " + request.getChoice());
    }
}