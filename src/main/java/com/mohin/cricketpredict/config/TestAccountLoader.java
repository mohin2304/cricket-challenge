package com.mohin.cricketpredict.config;

import com.mohin.cricketpredict.model.User;
import com.mohin.cricketpredict.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

// Makes the test accounts when the app starts (no sign-up page, PDD 2.4 and 6)
@Component
public class TestAccountLoader implements CommandLineRunner {

    @Autowired
    UserRepository userRepository;

    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    // runs once after the app starts
    @Override
    public void run(String... args) {
        createUser("tester1", "cricket1");
        createUser("tester2", "cricket2");
        createUser("tester3", "cricket3");
        createUser("tester4", "cricket4");
        createUser("tester5", "cricket5");
        createUser("tester6", "cricket6");
        createUser("tester7", "cricket7");
        createUser("tester8", "cricket8");
    }

    private void createUser(String username, String password) {
        // already in the database? skip it, or UNIQUE username would fail
        if (userRepository.findByUsername(username) != null) {
            return; // already exists, so skip it
        }

        User user = new User();
        user.setUsername(username);
        // save the hash, not the real password
        user.setPasswordHash(encoder.encode(password));
        userRepository.save(user);

        System.out.println("Created test account: " + username);
    }
}
