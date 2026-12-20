package com.SentinelAI.sentinelai.log.controller;


import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.SentinelAI.sentinelai.common.response.ApiResponse;
import com.SentinelAI.sentinelai.log.dto.response.LogUploadResponse;
import com.SentinelAI.sentinelai.log.service.LogUploadService;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/logs")
public class LogController {

    private final LogUploadService logUploadService;

    public LogController(LogUploadService logUploadService) {
        this.logUploadService = logUploadService;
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
}
