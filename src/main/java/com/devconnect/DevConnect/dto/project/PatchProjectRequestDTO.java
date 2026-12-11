package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * What a client sends to change PART of a project (PATCH).
 * Every field is optional: null means "leave it as it is".
 */
public class PatchProjectRequestDTO {

    @Size(min = 2, max = 150, message = "Project title must be between 2 and 150 characters")
    private String projectTitle;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @URL(message = "Please enter a valid URL")
    private String githubUrl;

    private List<String> skills;   // null = unchanged; a list (even empty) = replace the tech stack

    public PatchProjectRequestDTO() {}

    public String getProjectTitle() {
        return projectTitle;
    }
    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }

    public String getGithubUrl() {
        return githubUrl;
    }
    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public List<String> getSkills() {
        return skills;
    }
    public void setSkills(List<String> skills) {
        this.skills = skills;
    }
}
