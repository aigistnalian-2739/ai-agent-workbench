package com.enterprise.workbench.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "skills")
public class Skill {
    @Id
    private String id;

    @Column(nullable = false, length = 50)
    private String stackSlug;

    @Column(nullable = false, length = 100)
    private String slug;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 20)
    private String scope;

    @Column(length = 64)
    private String ownerUserId;

    @Column(length = 64)
    private String parentSkillId;

    @Column(nullable = false, length = 30)
    private String agentRole;

    @Column(length = 500)
    private String subAgentSlugs;

    @Column(length = 500)
    private String allowedTools;

    @Lob
    @Column(nullable = false)
    private String markdownContent;

    private int version = 1;

    private Instant updatedAt = Instant.now();

    public Skill() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getStackSlug() { return stackSlug; }
    public void setStackSlug(String stackSlug) { this.stackSlug = stackSlug; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getScope() { return scope; }
    public void setScope(String scope) { this.scope = scope; }
    public String getOwnerUserId() { return ownerUserId; }
    public void setOwnerUserId(String ownerUserId) { this.ownerUserId = ownerUserId; }
    public String getParentSkillId() { return parentSkillId; }
    public void setParentSkillId(String parentSkillId) { this.parentSkillId = parentSkillId; }
    public String getAgentRole() { return agentRole; }
    public void setAgentRole(String agentRole) { this.agentRole = agentRole; }
    public String getSubAgentSlugs() { return subAgentSlugs; }
    public void setSubAgentSlugs(String subAgentSlugs) { this.subAgentSlugs = subAgentSlugs; }
    public String getAllowedTools() { return allowedTools; }
    public void setAllowedTools(String allowedTools) { this.allowedTools = allowedTools; }
    public String getMarkdownContent() { return markdownContent; }
    public void setMarkdownContent(String markdownContent) { this.markdownContent = markdownContent; }
    public int getVersion() { return version; }
    public void setVersion(int version) { this.version = version; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
