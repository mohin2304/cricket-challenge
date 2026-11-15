package com.mohin.cricketpredict.repository;

import com.mohin.cricketpredict.model.Ball;
import org.springframework.data.jpa.repository.JpaRepository;

// Saves and finds balls in MySQL. Spring writes the SQL for me
public interface BallRepository extends JpaRepository< Ball, Long> {
}