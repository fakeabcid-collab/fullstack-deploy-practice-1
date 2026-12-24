package com.practice.app;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@SpringBootApplication
@RestController
public class Application {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @PostConstruct
    public void createTable() {

        String sql = """
            CREATE TABLE IF NOT EXISTS app_users (
                id BIGINT PRIMARY KEY AUTO_INCREMENT,
                name VARCHAR(100) NOT NULL,
                username VARCHAR(100) NOT NULL UNIQUE,
                password VARCHAR(255) NOT NULL
            )
            """;

        jdbcTemplate.execute(sql);
    }

    @GetMapping("/api/health")
    public Map<String, String> health() {
        try {
            String msg = jdbcTemplate.queryForObject(
                "SELECT 'MySQL Connected Successfully via Spring Boot!'",
                String.class
            );

            return Map.of(
                "status", "ok",
                "message", msg
            );

        } catch (Exception e) {
            return Map.of(
                "status", "error",
                "message", "Database connection failed"
            );
        }
    }
}