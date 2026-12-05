package com.enterprise.workbench.model;

import jakarta.persistence.*;

@Entity
@Table(name = "knowledge_chunks")
public class KnowledgeChunk {
    @Id
    private String id;

    @Column(nullable = false, length = 50)
    private String stackSlug;

    @Column(nullable = false, length = 200)
    private String title;

    @Lob
    @Column(nullable = false)
    private String content;

    @Column(length = 255)
    private String sourceRef;

    public KnowledgeChunk() {}

    public KnowledgeChunk(String id, String stackSlug, String title, String content, String sourceRef) {
        this.id = id;
        this.stackSlug = stackSlug;
        this.title = title;
        this.content = content;
        this.sourceRef = sourceRef;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getStackSlug() { return stackSlug; }
    public void setStackSlug(String stackSlug) { this.stackSlug = stackSlug; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getSourceRef() { return sourceRef; }
    public void setSourceRef(String sourceRef) { this.sourceRef = sourceRef; }
}
