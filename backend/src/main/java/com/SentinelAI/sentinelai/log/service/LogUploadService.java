package com.SentinelAI.sentinelai.log.service;



import com.SentinelAI.sentinelai.auth.entity.User;
import com.SentinelAI.sentinelai.auth.repository.UserRepository;
import com.SentinelAI.sentinelai.log.dto.response.LogUploadResponse;
import com.SentinelAI.sentinelai.log.parser.LogParseResult;
import com.SentinelAI.sentinelai.project.entity.Project;
import com.SentinelAI.sentinelai.project.repository.ProjectRepository;
import com.SentinelAI.sentinelai.service.entity.Service;
import com.SentinelAI.sentinelai.service.repository.ServiceRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@org.springframework.stereotype.Service
public class LogUploadService {

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final ServiceRepository serviceRepository;
    private final LogParserService logParserService;
    private final LogStorageService logStorageService;

    public LogUploadService(
            UserRepository userRepository,
            ProjectRepository projectRepository,
            ServiceRepository serviceRepository,
            LogParserService logParserService,
            LogStorageService logStorageService
    ) {
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.serviceRepository = serviceRepository;
        this.logParserService = logParserService;
        this.logStorageService = logStorageService;
    }

    @Transactional
    public LogUploadResponse uploadLogs(
            Long projectId,
            Long serviceId,
            String email,
            MultipartFile file
    ) {

        // 1. Validate file
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Log file is empty");
        }

        String fileName = file.getOriginalFilename();

        if (fileName == null ||
                !(fileName.toLowerCase().endsWith(".log")
                || fileName.toLowerCase().endsWith(".txt")
                || fileName.toLowerCase().endsWith(".json"))) {

            throw new IllegalArgumentException(
                    "Only .log, .txt and .json files are supported"
            );
        }

        // 2. Find authenticated user
        User user = userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        // 3. Validate project ownership
        Project project = projectRepository.findByIdAndUserId(
                projectId, user.getId()
        ).orElseThrow(() ->
                new IllegalArgumentException("Project not found"));

        // 4. Validate optional service ownership
        Service service = null;

        if (serviceId != null) {
            service = serviceRepository.findByIdAndProjectId(
                    serviceId, projectId
            ).orElseThrow(() ->
                    new IllegalArgumentException(
                            "Service not found in this project"));
        }

        try {

            // 5. Read uploaded file
            byte[] content = file.getBytes();

            // 6. Parse logs
            LogParseResult parseResult =
                    logParserService.parse(fileName, content);

            // 7. Save parsed logs
            int savedRecords = logStorageService.saveLogs(
                    project, service, parseResult
            );

            // 8. Return upload summary
            return new LogUploadResponse(
                    projectId,
                    serviceId,
                    fileName,
                    parseResult.totalRecords(),
                    savedRecords,
                    parseResult.skippedRecords()
            );

        } catch (java.io.IOException ex) {
            throw new IllegalArgumentException(
                    "Unable to read uploaded log file", ex
            );
        }
    }
}

