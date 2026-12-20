package com.SentinelAI.sentinelai.log.repository;



import com.SentinelAI.sentinelai.log.entity.LogEntry;
import com.SentinelAI.sentinelai.log.entity.LogLevel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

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
}
