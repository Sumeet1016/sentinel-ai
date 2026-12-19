package com.SentinelAI.sentinelai.service.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.SentinelAI.sentinelai.service.entity.Service;

import java.util.List;
import java.util.Optional;

public interface ServiceRepository
        extends JpaRepository<Service, Long> {

    List<Service> findAllByProjectId(Long projectId);

    Optional<Service> findByIdAndProjectId(
            Long serviceId,
            Long projectId
    );

    boolean existsByProjectIdAndNameIgnoreCase(
            Long projectId,
            String name
    );
}