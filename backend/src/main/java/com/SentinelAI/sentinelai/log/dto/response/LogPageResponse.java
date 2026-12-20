package com.SentinelAI.sentinelai.log.dto.response;
import java.util.List;

public record LogPageResponse(
        List<LogResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean last
) {
}