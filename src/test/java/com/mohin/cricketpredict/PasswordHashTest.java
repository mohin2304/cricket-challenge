package com.mohin.cricketpredict;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;


class PasswordHashTest {

    @Test
    void tryBCrypt() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        String hash = encoder.encode("cricket123");
        System.out.println(hash);
        boolean ok = encoder.matches("cricket123", hash);
        System.out.println(ok);
        assertTrue(ok);
    }
    @Test
    void wrongPasswordIsRejected() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        String hash = encoder.encode("cricket123");
        boolean ok = encoder.matches("wrongPass", hash);

        System.out.println(ok);

        assertFalse(ok);
    }
}