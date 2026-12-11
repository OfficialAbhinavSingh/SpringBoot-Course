package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * What the API returns for a project. Skills are flattened to names, the owner is
 * shown by id, and memberCount is computed (it is not a column).
 */
public class ProjectResponseDTO {

    private Long projectId;
    private String projectTitle;
    private String description;
    private String githubUrl;
    private Long ownerId;
    private String ownerName;
    private List<String> skills = new ArrayList<>();
    private long memberCount;
    private LocalDateTime createdAt;

    public ProjectResponseDTO() {}

    // The one place where Project (entity) -> ProjectResponseDTO mapping lives.
    public static ProjectResponseDTO from(Project project, long memberCount) {
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.projectId = project.getProjectId();
        response.projectTitle = project.getProjectTitle();
        response.description = project.getDescription();
        response.githubUrl = project.getGithubUrl();
        response.createdAt = project.getCreatedAt();
        response.memberCount = memberCount;

        if (project.getOwner() != null) {
            response.ownerId = project.getOwner().getDeveloperId();
            response.ownerName = project.getOwner().getName();
        }
        if (project.getTechStack() != null) {
            for (Skill skill : project.getTechStack()) {
                response.skills.add(skill.getName());
            }
        }
        return response;
    }

    public Long getProjectId() {
        return projectId;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public List<String> getSkills() {
        return skills;
    }

    public long getMemberCount() {
        return memberCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
