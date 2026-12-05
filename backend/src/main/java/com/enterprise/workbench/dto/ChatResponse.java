package com.enterprise.workbench.dto;

import java.util.List;

public record ChatResponse(
        String recordId,
        String activeSkillName,
        String activeSkillScope,
        String providerUsed,
        String answer,
        List<TraceStep> traces
) {}
