package com.SentinelAI.sentinelai.incident.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.SentinelAI.sentinelai.auth.entity.User;
import com.SentinelAI.sentinelai.auth.repository.UserRepository;
import com.SentinelAI.sentinelai.incident.dto.IncidentPageResponse;
import com.SentinelAI.sentinelai.incident.dto.IncidentResponse;
import com.SentinelAI.sentinelai.incident.entity.Incident;
import com.SentinelAI.sentinelai.incident.entity.IncidentStatus;
import com.SentinelAI.sentinelai.incident.repository.IncidentRepository;
import com.SentinelAI.sentinelai.project.entity.Project;
import com.SentinelAI.sentinelai.project.repository.ProjectRepository;

import java.util.List;

@Service
public class IncidentQueryService {

    private final IncidentRepository incidentRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public IncidentQueryService(
            IncidentRepository incidentRepository,
            ProjectRepository projectRepository,
            UserRepository userRepository
    ) {
        this.incidentRepository = incidentRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<IncidentResponse> getProjectIncidents(
            Long projectId,
            String email,
            IncidentStatus status
    ) {

        Project project = getOwnedProject(projectId, email);

        List<Incident> incidents;

        if (status != null) {
            incidents =
                    incidentRepository
                            .findAllByProjectIdAndStatusOrderByLastSeenAtDesc(
                                    project.getId(),
                                    status
                            );
        } else {
            incidents =
                    incidentRepository
                            .findAllByProjectIdOrderByLastSeenAtDesc(
                                    project.getId()
                            );
        }

        return incidents.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public IncidentResponse getIncidentById(
            Long incidentId,
            String email
    ) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Incident not found")
                );

        if (!incident.getProject().getUser().getId()
                .equals(user.getId())) {

            throw new IllegalArgumentException("Incident not found");
        }

        return mapToResponse(incident);
    }

    private Project getOwnedProject(Long projectId, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        return projectRepository.findByIdAndUserId(
                        projectId,
                        user.getId()
                )
                .orElseThrow(() ->
                        new IllegalArgumentException("Project not found")
                );
    }

    private IncidentResponse mapToResponse(Incident incident) {

        return new IncidentResponse(
                incident.getId(),
                incident.getProject().getId(),
                incident.getService() != null
                        ? incident.getService().getId()
                        : null,
                incident.getTitle(),
                incident.getDescription(),
                incident.getSeverity(),
                incident.getStatus(),
                incident.getFingerprint(),
                incident.getFirstSeenAt(),
                incident.getLastSeenAt(),
                incident.getOccurrenceCount(),
                incident.getCreatedAt()
        );
    }



@Transactional(readOnly = true)
public IncidentPageResponse getProjectIncidentsPaged(
        Long projectId,
        String email,
        IncidentStatus status,
        int page,
        int size
) {

    Project project = getOwnedProject(projectId, email);

    if (page < 0) {
        throw new IllegalArgumentException(
                "Page number cannot be negative"
        );
    }

    if (size < 1 || size > 100) {
        throw new IllegalArgumentException(
                "Page size must be between 1 and 100"
        );
    }

    PageRequest pageRequest = PageRequest.of(
            page,
            size,
            Sort.by(Sort.Direction.DESC, "lastSeenAt")
    );

    Page<Incident> incidentPage;

    if (status != null) {
        incidentPage =
                incidentRepository.findAllByProjectIdAndStatus(
                        project.getId(),
                        status,
                        pageRequest
                );
    } else {
        incidentPage =
                incidentRepository.findAllByProjectId(
                        project.getId(),
                        pageRequest
                );
    }

    return new IncidentPageResponse(
            incidentPage.getContent()
                    .stream()
                    .map(this::mapToResponse)
                    .toList(),
            incidentPage.getNumber(),
            incidentPage.getSize(),
            incidentPage.getTotalElements(),
            incidentPage.getTotalPages(),
            incidentPage.isLast()
    );
}

}
