package com.mohin.cricketpredict.repository;

import com.mohin.cricketpredict.model.Ball;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;

// Saves and finds balls in MySQL. Spring writes the SQL for me
public interface BallRepository extends JpaRepository< Ball, Long> {

    // the ball people are predicting now (status OPEN)
    Ball findByMatchIdAndStatus(Long matchId, String status);

    // the last ball whose result was shown (highest seq with status CLOSED)
    Ball findFirstByMatchIdAndStatusOrderBySeqDesc(Long matchId, String status);

    // the next ball to open: the PENDING one with the lowest seq
    Ball findFirstByMatchIdAndStatusOrderBySeqAsc(Long matchId, String status);

    // same as findById, but LOCKS the ball row until the transaction ends (SELECT ... FOR UPDATE)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Ball findLockedById(Long id);

    // same as findByMatchIdAndStatus, but LOCKS the ball it finds
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Ball findLockedByMatchIdAndStatus(Long matchId, String status);

    // all the balls already shown (CLOSED), in order: used to add up the live score
    List<Ball> findByMatchIdAndStatusOrderBySeqAsc(Long matchId, String status);



}