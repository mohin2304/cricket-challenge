package com.mohin.cricketpredict.service;

import com.mohin.cricketpredict.dto.CurrentBallResponse;
import com.mohin.cricketpredict.model.Ball;
import com.mohin.cricketpredict.model.Match;
import com.mohin.cricketpredict.repository.BallRepository;
import com.mohin.cricketpredict.repository.MatchRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

// The match logic: the current ball
@Service
public class MatchService {

    // the prototype plays one match at a time: match 1 (Upton Park vs Dockland)
    static final Long MATCH_ID = 1L;

    @Autowired
    MatchRepository matchRepository;

    @Autowired
    BallRepository ballRepository;

    public CurrentBallResponse getCurrentBall() {
        CurrentBallResponse response = new CurrentBallResponse();

        // 1. the match name
        Match match = matchRepository.findById(MATCH_ID).orElse(null);
        response.setMatchName(match.getName());

        // 2. the OPEN ball: copy only over, batter and bowler (never its runs!)
        Ball open = ballRepository.findByMatchIdAndStatus(MATCH_ID, "OPEN");
        if (open != null) {
            response.setOverBall(open.getOverBall());
            response.setBatter(open.getBatter());
            response.setBowler(open.getBowler());
        }

        // 3. the last CLOSED ball: its result was already shown, so it's safe to send
        Ball last = ballRepository.findFirstByMatchIdAndStatusOrderBySeqDesc(MATCH_ID, "CLOSED");
        if (last != null) {
            response.setLastOverBall(last.getOverBall());
            response.setLastRuns(last.getRuns());
            response.setLastWicket(last.getWicket());
        }

        return response;
    }
}