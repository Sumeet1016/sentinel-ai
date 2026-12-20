package com.SentinelAI.sentinelai.log.parser;


import java.util.List;

public record LogParseResult(
        List<ParsedLog> logs,
        int totalRecords,
        int skippedRecords
) {
}

