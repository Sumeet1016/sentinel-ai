package com.SentinelAI.sentinelai.service.dto.response;

import java.time.LocalDateTime;

public record ServiceResponse(

        Long id,
        Long projectId,
        String name,
        String description,
        LocalDateTime createdAt

) {
}
