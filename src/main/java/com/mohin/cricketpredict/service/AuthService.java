package com.mohin.cricketpredict.service;

import com.mohin.cricketpredict.model.User;
import com.mohin.cricketpredict.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

// The login logic (S1, PDD 2.3)
@Service
public class AuthService {

    @Autowired
    UserRepository userRepository;

    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    // gives back the User if login is right, null if wrong
    public User login(String username, String password) {

        // 1. find the user with this username
        User user = userRepository.findByUsername(username);

        // 2. no user found? login fails (same answer as wrong password, so nobody learns which usernames exist)
        if (user == null) {
            return null;
        }

        // 3. password doesn't match the hash? login fails
        if (!encoder.matches(password, user.getPasswordHash())) {
            return null;
        }

        // 4. both checks passed, login is right
        return user;
    }
}