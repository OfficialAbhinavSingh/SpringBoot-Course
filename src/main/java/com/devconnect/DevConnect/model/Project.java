package com.devconnect.DevConnect.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Project {
    private Long id;
    private String title;
    private String description;
    private ProjectStatus status;
    private Long ownerId;               // id of the Developer who created the project
    private List<String> techStack;     // skills the project needs, e.g. ["Java", "React"]
    private LocalDateTime createdAt;

    public Project() {
        this.status = ProjectStatus.OPEN;
        this.techStack = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
    }

    public Project(String title, String description, Long ownerId) {
        this();
        this.title = title;
        this.description = description;
        this.ownerId = ownerId;
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }

    public ProjectStatus getStatus() {
        return status;
    }
    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public Long getOwnerId() {
        return ownerId;
    }
    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public List<String> getTechStack() {
        return techStack;
    }
    // Store a copy so the caller's list can't change ours, and never store null
    public void setTechStack(List<String> techStack) {
        this.techStack = new ArrayList<>();
        if (techStack != null) {
            this.techStack.addAll(techStack);
        }
    }

    public void addSkill(String skill) {
        this.techStack.add(skill);
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
