package com.mohin.cricketpredict.repository;

import com.mohin.cricketpredict.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

// Saves and finds users in MySQL. Spring writes the SQL for me
public interface UserRepository extends JpaRepository<User, Long> {

    // Spring reads the name: SELECT ... WHERE username = ?
    // gives null if no user has this username
    User findByUsername(String username);
}
