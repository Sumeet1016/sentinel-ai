package com.SentinelAI.sentinelai.log.service;

import org.springframework.stereotype.Service;

import com.SentinelAI.sentinelai.log.parser.ParsedLog;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.regex.Pattern;

@Service
public class LogFingerprintService {

    private static final Pattern UUID_PATTERN =
            Pattern.compile(
                    "\\b[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}\\b"
            );

    private static final Pattern TIMESTAMP_PATTERN =
            Pattern.compile(
                    "\\b\\d{4}-\\d{2}-\\d{2}[ T]\\d{2}:\\d{2}:\\d{2}(?:\\.\\d+)?\\b"
            );

    private static final Pattern IPV4_PATTERN =
            Pattern.compile(
                    "\\b(?:\\d{1,3}\\.){3}\\d{1,3}\\b"
            );

    // Replace long numeric identifiers, but preserve short values
    // such as HTTP status codes (500) and error codes.
    private static final Pattern LONG_NUMBER_PATTERN =
            Pattern.compile("\\b\\d{4,}\\b");

    public String generateFingerprint(ParsedLog parsedLog) {

        String normalizedMessage =
                normalize(parsedLog.message());

        String normalizedException =
                normalize(getRootCause(parsedLog.exception()));

        String signature =
                normalizedMessage + "|" + normalizedException;

        return generateSha256(signature);
    }

    private String normalize(String value) {

        if (value == null || value.isBlank()) {
            return "";
        }

        String normalized = value;

        normalized = UUID_PATTERN.matcher(normalized)
                .replaceAll("<UUID>");

        normalized = TIMESTAMP_PATTERN.matcher(normalized)
                .replaceAll("<TIMESTAMP>");

        normalized = IPV4_PATTERN.matcher(normalized)
                .replaceAll("<IP>");

        normalized = LONG_NUMBER_PATTERN.matcher(normalized)
                .replaceAll("<NUMBER>");

        normalized = normalized
                .replaceAll("\\s+", " ")
                .trim()
                .toLowerCase();

        return normalized;
    }

    private String getRootCause(String exception) {

        if (exception == null || exception.isBlank()) {
            return "";
        }

        String[] lines = exception.split("\\R");

        // Use the deepest "Caused by:" line when available.
        String rootCause = "";

        for (String line : lines) {
            if (line.trim().startsWith("Caused by:")) {
                rootCause = line.trim();
            }
        }

        if (!rootCause.isEmpty()) {
            return rootCause;
        }

        return lines[0].trim();
    }

    private String generateSha256(String value) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    value.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is not available",
                    exception
            );
        }
    }
}

