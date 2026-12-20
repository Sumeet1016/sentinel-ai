package com.SentinelAI.sentinelai.log.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.SentinelAI.sentinelai.auth.entity.User;
import com.SentinelAI.sentinelai.auth.repository.UserRepository;
import com.SentinelAI.sentinelai.log.dto.response.LogPageResponse;
import com.SentinelAI.sentinelai.log.dto.response.LogResponse;
import com.SentinelAI.sentinelai.log.entity.LogEntry;
import com.SentinelAI.sentinelai.log.entity.LogLevel;
import com.SentinelAI.sentinelai.log.repository.LogRepository;
import com.SentinelAI.sentinelai.project.repository.ProjectRepository;
import com.SentinelAI.sentinelai.service.repository.ServiceRepository;

@Service
@Transactional(readOnly = true)
public class LogQueryService {

    private final LogRepository logRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ServiceRepository serviceRepository;



    public LogQueryService(
            LogRepository logRepository,
            ProjectRepository projectRepository,
            UserRepository userRepository,
            ServiceRepository serviceRepository
    ) {
        this.logRepository = logRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.serviceRepository=serviceRepository;
    }

    public LogPageResponse getLogs(
            Long projectId,
            String email,
            LogLevel level,
            Long serviceId,
            int page,
            int size,
            String sortBy,
            String direction
    ) {

        validateProjectOwnership(projectId, email);

        if (serviceId != null) {
             serviceRepository.findByIdAndProjectId(serviceId, projectId)
            .orElseThrow(() ->
                    new IllegalArgumentException(
                            "Service not found in this project"
                    ));
            // Verify that the service belongs to this project.
            // The log query itself also filters by projectId.
            // A service from another project must not be accepted.
            // We check service existence through the matching logs
            // only after validating the parent project.
        }

        if (page < 0) {
            throw new IllegalArgumentException("Page cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }

        if (!sortBy.equals("timestamp") &&
                !sortBy.equals("createdAt") &&
                !sortBy.equals("level")) {
            throw new IllegalArgumentException("Invalid sort field");
        }

        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Direction must be ASC or DESC"
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );

        Page<LogEntry> logPage =
                logRepository.findLogsWithFilters(
                        projectId,
                        level,
                        serviceId,
                        pageable
                );

        return new LogPageResponse(
                logPage.getContent()
                        .stream()
                        .map(this::mapToResponse)
                        .toList(),
                logPage.getNumber(),
                logPage.getSize(),
                logPage.getTotalElements(),
                logPage.getTotalPages(),
                logPage.isLast()
        );
    }

    public LogResponse getLogById(
            Long projectId,
            Long logId,
            String email
    ) {

        validateProjectOwnership(projectId, email);

        LogEntry log = logRepository.findByIdAndProjectId(
                logId, projectId
        ).orElseThrow(() ->
                new IllegalArgumentException("Log not found"));

        return mapToResponse(log);
    }

    private void validateProjectOwnership(
            Long projectId,
            String email
    ) {

        User user = userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        projectRepository.findByIdAndUserId(
                projectId, user.getId()
        ).orElseThrow(() ->
                new IllegalArgumentException("Project not found"));
    }

    private LogResponse mapToResponse(LogEntry log) {

        return new LogResponse(
                log.getId(),
                log.getProject().getId(),
                log.getService() != null
                        ? log.getService().getId()
                        : null,
                log.getLevel(),
                log.getMessage(),
                log.getException(),
                log.getTimestamp(),
                log.getFingerprint(),
                log.getCreatedAt()
        );
    }
}

