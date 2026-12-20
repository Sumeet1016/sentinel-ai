package com.SentinelAI.sentinelai.log.parser;

import java.time.LocalDateTime;

import com.SentinelAI.sentinelai.log.entity.LogLevel;

public record ParsedLog(
        LogLevel level,
        String message,
        String exception,
        LocalDateTime timestamp
) {
}

