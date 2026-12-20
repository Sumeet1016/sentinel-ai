
package com.SentinelAI.sentinelai;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.ObjectMapper;

import com.SentinelAI.sentinelai.log.parser.LogParseResult;
import com.SentinelAI.sentinelai.log.parser.ParsedLog;
import com.SentinelAI.sentinelai.log.service.LogParserService;
import com.SentinelAI.sentinelai.log.entity.LogLevel;

class LogParserServiceTest {

    private final LogParserService parser =
            new LogParserService(new ObjectMapper());

    @Test
    void testPlainTextParsing() throws Exception {

        String content = """
            2026-12-20 10:30:00 INFO Application started
            2026-12-20 10:31:00 WARN Connection pool is nearly full
            2026-12-20 10:32:00 ERROR Database connection failed
            java.sql.SQLException: Connection refused
                at com.example.Database.connect(Database.java:45)
            2026-12-20 10:33:00 DEBUG Retry attempt started
            """;

        LogParseResult result = parser.parse(
            "sample.log",
            content.getBytes(StandardCharsets.UTF_8)
        );

        assertEquals(4, result.totalRecords());
        assertEquals(0, result.skippedRecords());
        assertEquals(4, result.logs().size());

        long errorCount = result.logs().stream()
            .filter(log -> log.level() == LogLevel.ERROR)
            .count();

        assertEquals(1, errorCount);

        long exceptionCount = result.logs().stream()
            .filter(log -> log.exception() != null)
            .count();

        assertEquals(1, exceptionCount);

        ParsedLog errorLog = result.logs().stream()
            .filter(log -> log.level() == LogLevel.ERROR)
            .findFirst()
            .orElseThrow();

        assertTrue(errorLog.exception().contains(
            "Connection refused"
        ));

        System.out.println("PLAIN TEXT TEST PASSED");
        System.out.println("Total: " + result.totalRecords());
        System.out.println("Parsed: " + result.logs().size());
        System.out.println("Skipped: " + result.skippedRecords());
    }

    @Test
    void testJsonParsing() {

        String json = """
            [
                {
                    "timestamp": "2026-12-20 10:30:00",
                    "level": "INFO",
                    "message": "Application started"
                },
                {
                    "timestamp": "2026-12-20 10:31:00",
                    "level": "ERROR",
                    "message": "Database failed",
                    "exception": "Connection refused"
                },
                {
                    "timestamp": "invalid",
                    "level": "UNKNOWN",
                    "message": ""
                }
            ]
            """;

        LogParseResult result = parser.parse(
            "sample.json",
            json.getBytes(StandardCharsets.UTF_8)
        );

        assertEquals(3, result.totalRecords());
        assertEquals(2, result.logs().size());
        assertEquals(1, result.skippedRecords());

        System.out.println("JSON TEST PASSED");
        System.out.println("Total: " + result.totalRecords());
        System.out.println("Parsed: " + result.logs().size());
        System.out.println("Skipped: " + result.skippedRecords());
    }
}
