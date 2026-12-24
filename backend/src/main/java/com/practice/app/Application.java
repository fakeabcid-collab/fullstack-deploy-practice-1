package com.practice.app;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@SpringBootApplication
@RestController
@CrossOrigin(origins = "*")
public class Application {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @GetMapping("/api/health")
    public Map<String, String> health() {
        try {
            String msg = jdbcTemplate.queryForObject(
                "SELECT 'MySQL Connected Successfully via Spring Boot!'",
                String.class
            );
            return Map.of("status", "ok", "message", msg);
        } catch (Exception e) {
            return Map.of("status", "error", "message", e.getMessage());
        }
    }
}