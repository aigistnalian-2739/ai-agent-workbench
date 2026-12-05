package com.enterprise.workbench.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "chat_records")
public class ChatRecord {
    @Id
    private String id;

    @Column(nullable = false, length = 64)
    private String userId;

    @Column(nullable = false, length = 50)
    private String stackSlug;

    @Column(nullable = false, length = 100)
    private String skillSlug;

    @Lob
    @Column(nullable = false)
    private String userPrompt;

    @Lob
    @Column(nullable = false)
    private String assistantResponse;

    @Lob
    private String traceJson;

    private Instant createdAt = Instant.now();

    public ChatRecord() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getStackSlug() { return stackSlug; }
    public void setStackSlug(String stackSlug) { this.stackSlug = stackSlug; }
    public String getSkillSlug() { return skillSlug; }
    public void setSkillSlug(String skillSlug) { this.skillSlug = skillSlug; }
    public String getUserPrompt() { return userPrompt; }
    public void setUserPrompt(String userPrompt) { this.userPrompt = userPrompt; }
    public String getAssistantResponse() { return assistantResponse; }
    public void setAssistantResponse(String assistantResponse) { this.assistantResponse = assistantResponse; }
    public String getTraceJson() { return traceJson; }
    public void setTraceJson(String traceJson) { this.traceJson = traceJson; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
