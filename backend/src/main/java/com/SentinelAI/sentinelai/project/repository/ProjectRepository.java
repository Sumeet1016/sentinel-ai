package com.SentinelAI.sentinelai.project.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.SentinelAI.sentinelai.project.entity.Project;

import java.util.List;
import java.util.Optional;

public interface ProjectRepository
        extends JpaRepository<Project, Long> {

    List<Project> findAllByUserId(Long userId);

    Optional<Project> findByIdAndUserId(
            Long projectId,
            Long userId
    );

    boolean existsByUserIdAndNameIgnoreCase(
            Long userId,
            String name
    );
}