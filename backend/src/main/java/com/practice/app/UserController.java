package com.practice.app;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final BCryptPasswordEncoder encoder =
            new BCryptPasswordEncoder();

    public record UserRequest(
            String name,
            String username,
            String password
    ) {}

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(
            @RequestBody UserRequest user) {

        if (user.name() == null || user.name().isBlank()
                || user.username() == null || user.username().isBlank()
                || user.password() == null || user.password().isBlank()) {

            return ResponseEntity.badRequest().body(
                Map.of("message", "All fields are required")
            );
        }

        if (user.name().length() > 100
                || user.username().length() > 100
                || user.password().length() < 8
                || user.password().getBytes(StandardCharsets.UTF_8).length > 72) {

            return ResponseEntity.badRequest().body(
                Map.of("message",
                    "Invalid field length. Password must be at least 8 characters and at most 72 bytes.")
            );
        }

        try {
            String hashedPassword = encoder.encode(user.password());

            String sql = """
                INSERT INTO app_users (name, username, password)
                VALUES (?, ?, ?)
                """;

            jdbcTemplate.update(
                sql,
                user.name().trim(),
                user.username().trim(),
                hashedPassword
            );

            return ResponseEntity.status(201).body(
                Map.of("message", "User registered successfully!")
            );

        } catch (DuplicateKeyException e) {

            return ResponseEntity.status(409).body(
                Map.of("message", "Username already exists")
            );
        }
    }
}