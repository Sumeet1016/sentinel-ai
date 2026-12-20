package com.SentinelAI.sentinelai.log.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.SentinelAI.sentinelai.log.entity.LogEntry;
import com.SentinelAI.sentinelai.log.parser.LogParseResult;
import com.SentinelAI.sentinelai.log.parser.ParsedLog;
import com.SentinelAI.sentinelai.log.repository.LogRepository;
import com.SentinelAI.sentinelai.project.entity.Project;

import java.util.List;

@Service
public class LogStorageService {

    private final LogRepository logRepository;

    public LogStorageService(LogRepository logRepository) {
        this.logRepository = logRepository;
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
                        parsedLog, project, service
                ))
                .toList();

        if (entries.isEmpty()) {
            return 0;
        }

        return logRepository.saveAll(entries).size();
    }

    private LogEntry mapToEntity(
            ParsedLog parsedLog,
            Project project,
            com.SentinelAI.sentinelai.service.entity.Service service
    ) {

        LogEntry entry = new LogEntry();

        entry.setProject(project);
        entry.setService(service);
        entry.setLevel(parsedLog.level());
        entry.setMessage(parsedLog.message());
        entry.setException(parsedLog.exception());
        entry.setTimestamp(parsedLog.timestamp());

        return entry;
    }
}