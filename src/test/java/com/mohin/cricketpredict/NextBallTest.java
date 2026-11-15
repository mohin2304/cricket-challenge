package com.mohin.cricketpredict;

import com.mohin.cricketpredict.model.Ball;
import com.mohin.cricketpredict.repository.BallRepository;
import com.mohin.cricketpredict.repository.MatchRepository;
import com.mohin.cricketpredict.service.MatchService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;

// S2: a full simulated match plays from start to finish in the correct order (PDD 2.3)
// @Transactional undoes everything afterwards, so my real data isn't changed
@SpringBootTest
@Transactional
class NextBallTest {

    @Autowired
    MatchService matchService;

    @Autowired
    BallRepository ballRepository;

    @Autowired
    MatchRepository matchRepository;

    @Test
    void wholeMatchPlaysInOrder() {
        // start fresh: every ball back to PENDING
        for (Ball ball : ballRepository.findAll()) {
            ball.setStatus("PENDING");
            ballRepository.save(ball);
        }

        // press "Next ball" 64 times: each time the OPEN ball must be the next one in order
        for (int seq = 1; seq <= 64; seq++) {
            matchService.nextBall();
            Ball open = ballRepository.findByMatchIdAndStatus(1L, "OPEN");
            assertEquals(seq, open.getSeq());
        }

        // one more press: no balls left, so the match is finished
        assertEquals("Match finished", matchService.nextBall());
        assertEquals("FINISHED", matchRepository.findById(1L).orElse(null).getStatus());
    }
}