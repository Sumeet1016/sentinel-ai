package com.SentinelAI.sentinelai.incident.service;


import org.springframework.transaction.annotation.Transactional;

import com.SentinelAI.sentinelai.incident.entity.Incident;
import com.SentinelAI.sentinelai.incident.entity.IncidentSeverity;
import com.SentinelAI.sentinelai.incident.entity.IncidentStatus;
import com.SentinelAI.sentinelai.incident.repository.IncidentRepository;
import com.SentinelAI.sentinelai.log.entity.LogEntry;
import com.SentinelAI.sentinelai.log.entity.LogLevel;

import java.time.LocalDateTime;
import java.util.Optional;

@org.springframework.stereotype.Service
public class IncidentDetectionService {

    private final IncidentRepository incidentRepository;

    public IncidentDetectionService(
            IncidentRepository incidentRepository
    ) {
        this.incidentRepository = incidentRepository;
    }

    @Transactional
    public Optional<Incident> detectIncident(LogEntry logEntry) {

        // For MVP, create incidents only for ERROR logs.
        if (logEntry.getLevel() != LogLevel.ERROR) {
            return Optional.empty();
        }

        Long projectId = logEntry.getProject().getId();

        Long serviceId = logEntry.getService() != null
                ? logEntry.getService().getId()
                : null;

        String fingerprint = logEntry.getFingerprint();

        if (fingerprint == null || fingerprint.isBlank()) {
            throw new IllegalArgumentException(
                    "Log fingerprint cannot be empty"
            );
        }

        LocalDateTime logTime = logEntry.getTimestamp();

        if (logTime == null) {
            throw new IllegalArgumentException(
                    "Log timestamp cannot be empty"
            );
        }

        Optional<Incident> existingIncident =
                incidentRepository
                        .findByProjectIdAndServiceIdAndFingerprint(
                                projectId,
                                serviceId,
                                fingerprint
                        );

        if (existingIncident.isPresent()) {

            Incident incident = existingIncident.get();

            // Increase occurrence count.
            incident.setOccurrenceCount(
                    incident.getOccurrenceCount() + 1
            );

            // Preserve chronological first and last occurrence.
            if (logTime.isBefore(incident.getFirstSeenAt())) {
                incident.setFirstSeenAt(logTime);
            }

            if (logTime.isAfter(incident.getLastSeenAt())) {
                incident.setLastSeenAt(logTime);
            }

            // Reopen an incident if the same error happens again.
            if (incident.getStatus() == IncidentStatus.RESOLVED) {
                incident.setStatus(IncidentStatus.OPEN);
            }

            return Optional.of(
                    incidentRepository.save(incident)
            );
        }

        // Create a new incident.
        Incident incident = new Incident();

        incident.setProject(logEntry.getProject());
        incident.setService(logEntry.getService());

        incident.setTitle(generateTitle(logEntry.getMessage()));

        incident.setDescription(
                "Automatically detected recurring error: "
                        + logEntry.getMessage()
        );

        incident.setSeverity(IncidentSeverity.HIGH);
        incident.setStatus(IncidentStatus.OPEN);

        incident.setFingerprint(fingerprint);

        incident.setFirstSeenAt(logTime);
        incident.setLastSeenAt(logTime);

        incident.setOccurrenceCount(1L);

        return Optional.of(
                incidentRepository.save(incident)
        );
    }

    private String generateTitle(String message) {

        if (message == null || message.isBlank()) {
            return "Unknown production error";
        }

        String title = message.trim();

        // Keep title within a reasonable database column length.
        if (title.length() > 200) {
            title = title.substring(0, 197) + "...";
        }

        return title;
    }
}
