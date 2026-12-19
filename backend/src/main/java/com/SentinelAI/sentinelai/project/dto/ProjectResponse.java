package com.SentinelAI.sentinelai.project.dto;

import java.time.LocalDateTime;
import com.SentinelAI.sentinelai.project.entity.ProjectEnvironment;

public record ProjectResponse(
        Long id,
        String name,
        String description,
        ProjectEnvironment environment,
        LocalDateTime createdAt
) {
}