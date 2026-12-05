package com.enterprise.workbench.model;

import jakarta.persistence.*;

@Entity
@Table(name = "tech_stacks")
public class TechStack {
    @Id
    private String id;

    @Column(unique = true, nullable = false, length = 50)
    private String slug;

    @Column(nullable = false, length = 100)
    private String displayName;

    @Column(length = 500)
    private String description;

    @Lob
    @Column(nullable = false)
    private String systemPreamble;

    private boolean active = true;

    public TechStack() {}

    public TechStack(String id, String slug, String displayName, String description, String systemPreamble) {
        this.id = id;
        this.slug = slug;
        this.displayName = displayName;
        this.description = description;
        this.systemPreamble = systemPreamble;
        this.active = true;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getSystemPreamble() { return systemPreamble; }
    public void setSystemPreamble(String systemPreamble) { this.systemPreamble = systemPreamble; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
