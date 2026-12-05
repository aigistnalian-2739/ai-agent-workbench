package com.enterprise.workbench.model;

import jakarta.persistence.*;

@Entity
@Table(name = "user_profiles")
public class UserProfile {
    @Id
    private String id;

    @Column(unique = true, nullable = false, length = 150)
    private String email;

    @Column(nullable = false, length = 150)
    private String displayName;

    @Column(length = 100)
    private String department;

    @Column(length = 100)
    private String roleTitle;

    @Column(nullable = false, length = 50)
    private String defaultStackSlug;

    @Column(length = 30)
    private String preferredProvider;

    @Column(length = 100)
    private String preferredModel;

    public UserProfile() {}

    public UserProfile(String id, String email, String displayName, String department,
                       String roleTitle, String defaultStackSlug, String preferredProvider, String preferredModel) {
        this.id = id;
        this.email = email;
        this.displayName = displayName;
        this.department = department;
        this.roleTitle = roleTitle;
        this.defaultStackSlug = defaultStackSlug;
        this.preferredProvider = preferredProvider;
        this.preferredModel = preferredModel;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getRoleTitle() { return roleTitle; }
    public void setRoleTitle(String roleTitle) { this.roleTitle = roleTitle; }
    public String getDefaultStackSlug() { return defaultStackSlug; }
    public void setDefaultStackSlug(String defaultStackSlug) { this.defaultStackSlug = defaultStackSlug; }
    public String getPreferredProvider() { return preferredProvider; }
    public void setPreferredProvider(String preferredProvider) { this.preferredProvider = preferredProvider; }
    public String getPreferredModel() { return preferredModel; }
    public void setPreferredModel(String preferredModel) { this.preferredModel = preferredModel; }
}
