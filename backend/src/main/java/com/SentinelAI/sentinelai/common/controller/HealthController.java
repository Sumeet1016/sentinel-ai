package com.SentinelAI.sentinelai.common.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

    private final JdbcTemplate jdbcTemplate;

    public HealthController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public Map<String, String> health() {
        return Map.of(
                "application", "SentinelAI",
                "status", "UP"
        );
    }

    @GetMapping("/db")
    public Map<String, String> databaseHealth() {
        jdbcTemplate.queryForObject("SELECT 1", Integer.class);

        return Map.of(
                "database", "PostgreSQL",
                "status", "CONNECTED"
        );
    }
}