package com.SentinelAI.sentinelai.incident.dto;




import java.time.LocalDateTime;

import com.SentinelAI.sentinelai.incident.entity.IncidentSeverity;
import com.SentinelAI.sentinelai.incident.entity.IncidentStatus;

public record IncidentResponse(
        Long id,
        Long projectId,
        Long serviceId,
        String title,
        String description,
        IncidentSeverity severity,
        IncidentStatus status,
        String fingerprint,
        LocalDateTime firstSeenAt,
        LocalDateTime lastSeenAt,
        Long occurrenceCount,
        LocalDateTime createdAt
) {
}
