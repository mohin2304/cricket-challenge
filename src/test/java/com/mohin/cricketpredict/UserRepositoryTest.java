package com.mohin.cricketpredict;

import com.mohin.cricketpredict.model.User;
import com.mohin.cricketpredict.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@Transactional
class UserRepositoryTest {

    @Autowired
    UserRepository userRepository;

    @Test
    void saveAndFindUser() {
        User user = new User();
        user.setUsername("testuser");
        user.setPasswordHash("fakehash");
        userRepository.save(user);

        User found = userRepository.findByUsername("testuser");

        assertNotNull(found);
        assertEquals("fakehash", found.getPasswordHash());
    }
}