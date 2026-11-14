package com.mohin.cricketpredict;

import com.mohin.cricketpredict.model.User;
import com.mohin.cricketpredict.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Checks the test accounts were made and tester1 can log in (S1)
@SpringBootTest
class TestAccountLoaderTest {

    @Autowired
    UserRepository userRepository;

    @Test
    void tester1CanLogInWithHashedPassword() {
        User user = userRepository.findByUsername("tester1");
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        assertNotNull(user);                                           // the account exists
        assertNotEquals("cricket1", user.getPasswordHash());           // the real password is NOT stored
        assertTrue(encoder.matches("cricket1", user.getPasswordHash())); // but it still matches
    }
}
