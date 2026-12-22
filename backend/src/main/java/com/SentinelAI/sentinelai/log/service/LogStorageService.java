
package com.SentinelAI.sentinelai.log.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.SentinelAI.sentinelai.log.entity.LogEntry;
import com.SentinelAI.sentinelai.log.parser.LogParseResult;
import com.SentinelAI.sentinelai.log.parser.ParsedLog;
import com.SentinelAI.sentinelai.log.repository.LogRepository;
import com.SentinelAI.sentinelai.project.entity.Project;
import com.SentinelAI.sentinelai.incident.service.IncidentDetectionService;

import java.util.List;

@Service
public class LogStorageService {

    private final LogRepository logRepository;
    private final LogFingerprintService fingerprintService;
    private final IncidentDetectionService incidentDetectionService;

    public LogStorageService(
            LogRepository logRepository,
            LogFingerprintService fingerprintService,
            IncidentDetectionService incidentDetectionService
    ) {
        this.logRepository = logRepository;
        this.fingerprintService = fingerprintService;
        this.incidentDetectionService = incidentDetectionService;
    }

    @Transactional
    public int saveLogs(
            Project project,
            com.SentinelAI.sentinelai.service.entity.Service service,
            LogParseResult parseResult
    ) {

        List<LogEntry> entries = parseResult.logs()
                .stream()
                .map(parsedLog -> mapToEntity(
                        parsedLog,
                        project,
                        service
                ))
                .toList();

        if (entries.isEmpty()) {
            return 0;
        }

        List<LogEntry> savedLogs = logRepository.saveAll(entries);

        for(LogEntry logEntry : savedLogs) {
            incidentDetectionService.detectIncident(logEntry);
        }


        return savedLogs.size();
    }

    private LogEntry mapToEntity(
            ParsedLog parsedLog,
            Project project,
            com.SentinelAI.sentinelai.service.entity.Service service
    ) {

        LogEntry logEntry = new LogEntry();

        logEntry.setProject(project);
        logEntry.setService(service);
        logEntry.setLevel(parsedLog.level());
        logEntry.setMessage(parsedLog.message());
        logEntry.setException(parsedLog.exception());
        logEntry.setTimestamp(parsedLog.timestamp());

        String fingerprint =
                fingerprintService.generateFingerprint(parsedLog);

        logEntry.setFingerprint(fingerprint);

        return logEntry;
    }
}
