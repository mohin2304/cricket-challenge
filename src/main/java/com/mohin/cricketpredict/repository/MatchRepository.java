package com.mohin.cricketpredict.repository;

import com.mohin.cricketpredict.model.Match;
import org.springframework.data.jpa.repository.JpaRepository;

// Saves and finds matches in MySQL. Spring writes the SQL for me
public interface MatchRepository extends JpaRepository<Match, Long> {
}