package com.mohin.cricketpredict;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;


// Checks that BCrypt works before I use it for login (S1)
class PasswordHashTest {

    // right password should match its hash
    @Test
    void tryBCrypt() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        // hash looks different every time because of the salt
        String hash = encoder.encode("cricket123");
        System.out.println(hash);
        boolean ok = encoder.matches("cricket123", hash);
        System.out.println(ok);
        assertTrue(ok);
    }
    // wrong password should NOT match (S1: wrong password rejected)
    @Test
    void wrongPasswordIsRejected() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        String hash = encoder.encode("cricket123");
        boolean ok = encoder.matches("wrongPass", hash);

        System.out.println(ok);

        assertFalse(ok);
    }
}
