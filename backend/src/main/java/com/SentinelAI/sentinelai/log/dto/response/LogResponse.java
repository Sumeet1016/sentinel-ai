package com.SentinelAI.sentinelai.log.dto.response;

import com.SentinelAI.sentinelai.log.entity.LogLevel;

import java.time.LocalDateTime;

public record LogResponse(

        Long id,
        Long projectId,
        Long serviceId,
        LogLevel level,
        String message,
        String exception,
        LocalDateTime timestamp,
        String fingerprint,
        LocalDateTime createdAt

) {
}
