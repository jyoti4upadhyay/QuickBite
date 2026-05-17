package com.quickbite.auth.repository;

import com.quickbite.auth.entity.User;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldFindByEmail() {
        User user = User.builder()
                .fullName("Jyoti")
                .email("jyoti@gmail.com")
                .passwordHash("encoded-password")
                .phone("9999999999")
                .role(User.Role.CUSTOMER)
                .provider(User.AuthProvider.LOCAL)
                .isActive(true)
                .isLocked(false)
                .failedLoginAttempts(0)
                .build();

        userRepository.save(user);

        Optional<User> result = userRepository.findByEmail("jyoti@gmail.com");

        assertTrue(result.isPresent());
        assertEquals("jyoti@gmail.com", result.get().getEmail());
    }

    @Test
    void shouldCheckEmailExists() {
        User user = User.builder()
                .fullName("Jyoti")
                .email("jyoti2@gmail.com")
                .passwordHash("encoded-password")
                .phone("8888888888")
                .role(User.Role.CUSTOMER)
                .provider(User.AuthProvider.LOCAL)
                .isActive(true)
                .isLocked(false)
                .failedLoginAttempts(0)
                .build();

        userRepository.save(user);

        assertTrue(userRepository.existsByEmail("jyoti2@gmail.com"));
        assertFalse(userRepository.existsByEmail("unknown@gmail.com"));
    }
}