package com.mohin.cricketpredict.service;

import com.mohin.cricketpredict.dto.LeaderboardEntry;
import com.mohin.cricketpredict.model.Prediction;
import com.mohin.cricketpredict.model.User;
import com.mohin.cricketpredict.repository.PredictionRepository;
import com.mohin.cricketpredict.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

// The leaderboard (S5): built fresh from the stored predictions every time it's asked for
@Service
public class LeaderboardService {

    @Autowired
    UserRepository userRepository;

    @Autowired
    PredictionRepository predictionRepository;

    // readOnly: everything is read in one go, so everyone sees the same ranking
    @Transactional(readOnly = true)
    public List<LeaderboardEntry> getLeaderboard() {
        List<LeaderboardEntry> board = new ArrayList<>();

        // 1. ADD UP each user's points
        for (User user : userRepository.findAll()) {
            int total = 0;
            for (Prediction prediction : predictionRepository.findByUserId(user.getId())) {
                if (prediction.getPoints() != null) {      // not scored yet = no points yet
                    total = total + prediction.getPoints();
                }
            }
            LeaderboardEntry entry = new LeaderboardEntry();
            entry.setUsername(user.getUsername());
            entry.setPoints(total);
            board.add(entry);
        }

        // 2. SORT: biggest total first
        board.sort((a, b) -> b.getPoints() - a.getPoints());

        // 3. RANK: equal points share a rank (1, 1, 3)
        for (int i = 0; i < board.size(); i++) {
            LeaderboardEntry entry = board.get(i);
            if (i > 0 && entry.getPoints() == board.get(i - 1).getPoints()) {
                entry.setRank(board.get(i - 1).getRank());      // same points as the one above: same rank
            } else {
                entry.setRank(i + 1);                          // otherwise: my position in the list
            }
        }
        return board;
    }
}