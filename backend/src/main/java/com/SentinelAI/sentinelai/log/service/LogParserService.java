package com.SentinelAI.sentinelai.log.service;


import org.springframework.stereotype.Component;

import com.SentinelAI.sentinelai.log.entity.LogLevel;
import com.SentinelAI.sentinelai.log.parser.LogParseResult;
import com.SentinelAI.sentinelai.log.parser.ParsedLog;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.time.temporal.ChronoField;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class LogParserService {

    private final ObjectMapper objectMapper;

    private static final Pattern LOG_PATTERN = Pattern.compile(
        "^(?<timestamp>\\d{4}-\\d{2}-\\d{2}[ T]\\d{2}:\\d{2}:\\d{2}(?:[.,]\\d{1,9})?)\\s+" +
        "(?<level>INFO|WARN|ERROR|DEBUG)\\s+" +
        "(?<message>.*)$",
        Pattern.CASE_INSENSITIVE
    );

    private static final DateTimeFormatter TIMESTAMP_FORMATTER =
        new DateTimeFormatterBuilder()
            .appendPattern("yyyy-MM-dd")
            .optionalStart()
            .appendLiteral('T')
            .optionalEnd()
            .optionalStart()
            .appendLiteral(' ')
            .optionalEnd()
            .appendPattern("HH:mm:ss")
            .optionalStart()
            .appendFraction(ChronoField.NANO_OF_SECOND, 0, 9, true)
            .optionalEnd()
            .toFormatter();

    public LogParserService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public LogParseResult parse(String fileName, byte[] content) {

        if (fileName == null || content == null || content.length == 0) {
            throw new IllegalArgumentException("Invalid or empty log file");
        }

        String lowerName = fileName.toLowerCase(Locale.ROOT);

        if (lowerName.endsWith(".json")) {
            return parseJson(content);
        }

        if (lowerName.endsWith(".log") || lowerName.endsWith(".txt")) {
            return parsePlainText(new String(
                content, java.nio.charset.StandardCharsets.UTF_8
            ));
        }

        throw new IllegalArgumentException("Unsupported file format");
    }

    private LogParseResult parsePlainText(String content) {

        List<ParsedLog> logs = new ArrayList<>();

        String[] lines = content.split("\\R");

        ParsedLogBuilder current = null;
        int totalRecords = 0;
        int skippedRecords = 0;

        for (String line : lines) {

            Matcher matcher = LOG_PATTERN.matcher(line);

            if (matcher.matches()) {

                if (current != null) {
                    logs.add(current.build());
                }

                totalRecords++;

                try {
                    LocalDateTime timestamp = parseTimestamp(
                        matcher.group("timestamp")
                    );

                    LogLevel level = LogLevel.valueOf(
                        matcher.group("level").toUpperCase(Locale.ROOT)
                    );

                    current = new ParsedLogBuilder(
                        level,
                        matcher.group("message"),
                        timestamp
                    );

                } catch (RuntimeException ex) {
                    current = null;
                    skippedRecords++;
                }

            } else if (current != null) {

                // Attach stack trace / continuation lines to current log.
                current.appendException(line);

            } else if (!line.isBlank()) {
                skippedRecords++;
            }
        }

        if (current != null) {
            logs.add(current.build());
        }

        return new LogParseResult(
            List.copyOf(logs),
            totalRecords,
            skippedRecords
        );
    }

    private LogParseResult parseJson(byte[] content) {

        List<ParsedLog> logs = new ArrayList<>();

        try {
            JsonNode root = objectMapper.readTree(content);

            if (root == null || !root.isArray()) {
                throw new IllegalArgumentException(
                    "JSON log file must contain an array"
                );
            }

            int totalRecords = 0;
            int skippedRecords = 0;

            for (JsonNode node : root) {

                totalRecords++;

                try {
                    JsonNode timestampNode = node.get("timestamp");
                    JsonNode levelNode = node.get("level");
                    JsonNode messageNode = node.get("message");

                    if (timestampNode == null || !timestampNode.isTextual()
                            || levelNode == null || !levelNode.isTextual()
                            || messageNode == null || !messageNode.isTextual()
                            || messageNode.asText().isBlank()) {
                        throw new IllegalArgumentException("Invalid log fields");
                    }

                    LocalDateTime timestamp = parseTimestamp(
                        timestampNode.asText()
                    );

                    LogLevel level = LogLevel.valueOf(
                        levelNode.asText().toUpperCase(Locale.ROOT)
                    );

                    String exception = node.hasNonNull("exception")
                            ? node.get("exception").asText()
                            : null;

                    logs.add(new ParsedLog(
                        level,
                        messageNode.asText(),
                        exception,
                        timestamp
                    ));

                } catch (RuntimeException ex) {
                    skippedRecords++;
                }
            }

            return new LogParseResult(
                List.copyOf(logs),
                totalRecords,
                skippedRecords
            );

        } catch (RuntimeException ex) {
              throw new IllegalArgumentException(
                 "Invalid JSON log file", ex
        );
        }
    }

    private LocalDateTime parseTimestamp(String value) {

        String normalized = value.replace(',', '.');

        return LocalDateTime.parse(
            normalized,
            TIMESTAMP_FORMATTER
        );
    }

    private static class ParsedLogBuilder {

        private final LogLevel level;
        private final String message;
        private final LocalDateTime timestamp;
        private final StringBuilder exception = new StringBuilder();

        private ParsedLogBuilder(
                LogLevel level,
                String message,
                LocalDateTime timestamp
        ) {
            this.level = level;
            this.message = message;
            this.timestamp = timestamp;
        }

        private void appendException(String line) {

            if (!exception.isEmpty()) {
                exception.append("\n");
            }

            exception.append(line);
        }

        private ParsedLog build() {

            return new ParsedLog(
                level,
                message,
                exception.isEmpty() ? null : exception.toString(),
                timestamp
            );
        }
    }
}

