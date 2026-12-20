package com.SentinelAI.sentinelai.log.dto.response;

public record LogUploadResponse(

        Long projectId,
        Long serviceId,
        String fileName,
        int totalRecords,
        int savedRecords,
        int skippedRecords

) {
}
