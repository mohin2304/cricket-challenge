package com.mohin.cricketpredict.service;

import com.mohin.cricketpredict.dto.CurrentBallResponse;
import com.mohin.cricketpredict.model.Ball;
import com.mohin.cricketpredict.model.Match;
import com.mohin.cricketpredict.repository.BallRepository;
import com.mohin.cricketpredict.repository.MatchRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// The match logic: the current ball (Task 8) and the next ball (Task 9)
@Service
public class MatchService {

    // the prototype plays one match at a time: match 1 (Upton Park vs Dockland)
    static final Long MATCH_ID = 1L;

    @Autowired
    MatchRepository matchRepository;

    @Autowired
    BallRepository ballRepository;

    @Autowired
    ScoringService scoringService;

    public CurrentBallResponse getCurrentBall() {
        CurrentBallResponse response = new CurrentBallResponse();

        // 1. the match name
        Match match = matchRepository.findById(MATCH_ID).orElse(null);
        response.setMatchName(match.getName());

        // 2. the OPEN ball: copy only over, batter and bowler (never its runs!)
        Ball open = ballRepository.findByMatchIdAndStatus(MATCH_ID, "OPEN");
        if (open != null) {
            response.setBallId(open.getId());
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
        // 4. the live score: add up the balls already shown, innings by innings (like the leaderboard adds up points)
        int runs1 = 0, wickets1 = 0, runs2 = 0, wickets2 = 0;
        String overs1 = "0.0", overs2 = "0.0";
        for (Ball ball : ballRepository.findByMatchIdAndStatusOrderBySeqAsc(MATCH_ID, "CLOSED")) {
            if (ball.getInnings() == 1) {
                runs1 = runs1 + ball.getRuns();
                if (ball.getWicket()) { wickets1 = wickets1 + 1; }
                overs1 = ball.getOverBall();
            } else {
                runs2 = runs2 + ball.getRuns();
                if (ball.getWicket()) { wickets2 = wickets2 + 1; }
                overs2 = ball.getOverBall();
            }
        }

        // the team names come from the match name: "Upton Park CC vs Dockland CC"
        String[] teams = match.getName().split(" vs ");
        response.setTeam1(teams[0]);
        response.setTeam2(teams[1]);
        response.setTeam1Score(runs1 + "/" + wickets1);
        response.setTeam1Overs(overs1);
        response.setTeam2Score(runs2 + "/" + wickets2);
        response.setTeam2Overs(overs2);

        // which innings is on now: the open ball's innings (or the last ball's, between balls)
        if (open != null) {
            response.setInnings(open.getInnings());
        } else if (last != null) {
            response.setInnings(last.getInnings());
        } else {
            response.setInnings(1);
        }
        return response;
    }

    // "Next ball": close the open ball and open the next one, all in ONE transaction (PDD 4.3, S2)
    @Transactional
    public String nextBall() {

        Ball open = ballRepository.findLockedByMatchIdAndStatus(MATCH_ID, "OPEN");
        Match match = matchRepository.findById(MATCH_ID).orElse(null);
        if (open != null) {
            open.setStatus("CLOSED");
            ballRepository.save(open);
            scoringService.scoreBall(open);   // score every prediction for the ball that just closed (S4)
        }

        // 2. find the next ball to play: the lowest seq that hasn't been shown yet
        Ball next = ballRepository.findFirstByMatchIdAndStatusOrderBySeqAsc(MATCH_ID, "PENDING");

        // 3. no balls left? the match is over
        if (next == null) {
            match.setStatus("FINISHED");
            matchRepository.save(match);
            return "Match finished";
        }

        // 4. open the next ball for predictions, and the match is now live
        next.setStatus("OPEN");
        ballRepository.save(next);
        match.setStatus("LIVE");
        matchRepository.save(match);

        return "Ball " + next.getOverBall() + " is open";
    }
}