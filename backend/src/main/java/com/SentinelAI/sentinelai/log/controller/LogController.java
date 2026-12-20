package com.SentinelAI.sentinelai.log.controller;


import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.SentinelAI.sentinelai.common.response.ApiResponse;
import com.SentinelAI.sentinelai.log.dto.response.LogPageResponse;
import com.SentinelAI.sentinelai.log.dto.response.LogResponse;
import com.SentinelAI.sentinelai.log.dto.response.LogUploadResponse;
import com.SentinelAI.sentinelai.log.entity.LogLevel;
import com.SentinelAI.sentinelai.log.service.LogQueryService;
import com.SentinelAI.sentinelai.log.service.LogUploadService;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/logs")
public class LogController {

    private final LogUploadService logUploadService;
    private final LogQueryService logQueryService;

    public LogController(LogUploadService logUploadService,LogQueryService logQueryService) {
        this.logUploadService = logUploadService;
        this.logQueryService = logQueryService;
    }

    @PostMapping(
        value = "/upload",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<ApiResponse<LogUploadResponse>> uploadLogs(
            @PathVariable Long projectId,
            @RequestParam(required = false) Long serviceId,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        LogUploadResponse response = logUploadService.uploadLogs(
                projectId,
                serviceId,
                userDetails.getUsername(),
                file
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Logs uploaded successfully",
                        response
                ));
    }


@GetMapping
public ResponseEntity<ApiResponse<LogPageResponse>> getLogs(
        @PathVariable Long projectId,
        @RequestParam(required = false) LogLevel level,
        @RequestParam(required = false) Long serviceId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "timestamp") String sortBy,
        @RequestParam(defaultValue = "DESC") String direction,
        @AuthenticationPrincipal UserDetails userDetails
) {

    LogPageResponse response = logQueryService.getLogs(
            projectId,
            userDetails.getUsername(),
            level,
            serviceId,
            page,
            size,
            sortBy,
            direction
    );

    return ResponseEntity.ok(
            ApiResponse.success("Logs fetched successfully", response)
    );
}

@GetMapping("/{logId}")
public ResponseEntity<ApiResponse<LogResponse>> getLogById(
        @PathVariable Long projectId,
        @PathVariable Long logId,
        @AuthenticationPrincipal UserDetails userDetails
) {

    LogResponse response = logQueryService.getLogById(
            projectId,
            logId,
            userDetails.getUsername()
    );

    return ResponseEntity.ok(
            ApiResponse.success("Log fetched successfully", response)
    );
}

}
