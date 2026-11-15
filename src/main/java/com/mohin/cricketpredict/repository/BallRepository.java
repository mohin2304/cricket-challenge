package com.mohin.cricketpredict.repository;

import com.mohin.cricketpredict.model.Ball;
import org.springframework.data.jpa.repository.JpaRepository;

// Saves and finds balls in MySQL. Spring writes the SQL for me
public interface BallRepository extends JpaRepository< Ball, Long> {

    // the ball people are predicting now (status OPEN)
    Ball findByMatchIdAndStatus(Long matchId, String status);

    // the last ball whose result was shown (highest seq with status CLOSED)
    Ball findFirstByMatchIdAndStatusOrderBySeqDesc(Long matchId, String status);

    // the next ball to open: the PENDING one with the lowest seq
    Ball findFirstByMatchIdAndStatusOrderBySeqAsc(Long matchId, String status);



}