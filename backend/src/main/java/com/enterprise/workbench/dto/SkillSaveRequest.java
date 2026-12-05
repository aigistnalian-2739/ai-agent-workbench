package com.enterprise.workbench.dto;

public record SkillSaveRequest(
        String userId,
        String stackSlug,
        String slug,
        String name,
        String agentRole,
        String subAgentSlugs,
        String allowedTools,
        String markdownContent
) {}
