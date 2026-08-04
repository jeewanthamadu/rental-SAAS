package com.example.springproject.config;

import com.example.springproject.model.User;
import com.example.springproject.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Migrates legacy plaintext passwords to BCrypt on startup.
 */
@Component
@Order(1)
public class PasswordMigrationRunner implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(PasswordMigrationRunner.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public PasswordMigrationRunner(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        List<User> users = userRepository.findAll();
        int migrated = 0;
        for (User user : users) {
            String pwd = user.getPassword();
            if (pwd == null || pwd.isBlank()) continue;
            if (isBcrypt(pwd)) continue;
            user.setPassword(passwordEncoder.encode(pwd));
            userRepository.save(user);
            migrated++;
            logger.info("Migrated password hash for user: {}", user.getUsername());
        }
        if (migrated > 0) {
            logger.info("Password migration complete: {} user(s) updated", migrated);
        }
    }

    private boolean isBcrypt(String password) {
        return password.startsWith("$2a$")
                || password.startsWith("$2b$")
                || password.startsWith("$2y$");
    }
}
