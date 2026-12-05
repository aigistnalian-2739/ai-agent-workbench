package com.enterprise.workbench.dto;

public record ChatRequest(
        String userId,
        String stackSlug,
        String skillSlug,
        String prompt,
        boolean enableMultiAgent,
        boolean enableRag
) {}
