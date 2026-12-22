package com.SentinelAI.sentinelai.incident.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.SentinelAI.sentinelai.incident.entity.Incident;
import com.SentinelAI.sentinelai.incident.entity.IncidentStatus;

import java.util.List;
import java.util.Optional;

public interface IncidentRepository
        extends JpaRepository<Incident, Long> {

    // Find an incident using its project, service and fingerprint.
    Optional<Incident> findByProjectIdAndServiceIdAndFingerprint(
            Long projectId,
            Long serviceId,
            String fingerprint
    );

    // Find incidents belonging to a project.
    List<Incident> findAllByProjectIdOrderByLastSeenAtDesc(
            Long projectId
    );

    // Find incidents by project and status.
    List<Incident> findAllByProjectIdAndStatusOrderByLastSeenAtDesc(
            Long projectId,
            IncidentStatus status
    );

    // Find incidents belonging to a specific service.
    List<Incident> findAllByServiceIdOrderByLastSeenAtDesc(
            Long serviceId
    );

    // Pagination
   
        Page<Incident> findAllByProjectId(
        Long projectId,
        Pageable pageable);

        Page<Incident> findAllByProjectIdAndStatus(
        Long projectId,
        IncidentStatus status,
        Pageable pageable
        );


    
}

