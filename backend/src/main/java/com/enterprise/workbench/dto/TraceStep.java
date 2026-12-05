package com.enterprise.workbench.dto;

public record TraceStep(
        String stepType,
        String agentName,
        String summary,
        long latencyMs,
        String status
) {}
