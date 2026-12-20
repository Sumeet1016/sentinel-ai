package com.SentinelAI.sentinelai.log.repository;



import com.SentinelAI.sentinelai.log.entity.LogEntry;
import com.SentinelAI.sentinelai.log.entity.LogLevel;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LogRepository
        extends JpaRepository<LogEntry, Long> {

    List<LogEntry> findAllByProjectIdOrderByTimestampDesc(
            Long projectId
    );

    List<LogEntry> findAllByProjectIdAndLevelOrderByTimestampDesc(
            Long projectId,
            LogLevel level
    );

    List<LogEntry> findAllByServiceIdOrderByTimestampDesc(
            Long serviceId
    );

    @Query(
        value = """
            SELECT l FROM LogEntry l
            WHERE l.project.id = :projectId
            AND (:level IS NULL OR l.level = :level)
            AND (:serviceId IS NULL OR l.service.id = :serviceId)
            """,
        countQuery = """
            SELECT COUNT(l) FROM LogEntry l
            WHERE l.project.id = :projectId
            AND (:level IS NULL OR l.level = :level)
            AND (:serviceId IS NULL OR l.service.id = :serviceId)
            """
    )
    Page<LogEntry> findLogsWithFilters(
            @Param("projectId") Long projectId,
            @Param("level") LogLevel level,
            @Param("serviceId") Long serviceId,
            Pageable pageable
    );

    Optional<LogEntry> findByIdAndProjectId(
            Long logId,
            Long projectId
    );
}
