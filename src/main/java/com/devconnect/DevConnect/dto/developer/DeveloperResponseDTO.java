package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * What the API RETURNS for a developer. The entity stays internal; this class is
 * the public contract. Skills are flattened to names, so the client never sees
 * Skill ids or the Skill -> developers back-reference.
 */
public class DeveloperResponseDTO {

    private Long developerId;
    private String name;
    private String email;
    private String phoneNumber;
    private String bio;
    private List<String> skills = new ArrayList<>();
    private String linkedInURL;
    private String gitHubURL;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public DeveloperResponseDTO() {}

    // The one place where Developer (entity) -> DeveloperResponseDTO mapping lives.
    public static DeveloperResponseDTO from(Developer developer) {
        DeveloperResponseDTO response = new DeveloperResponseDTO();
        response.developerId = developer.getDeveloperId();
        response.name = developer.getName();
        response.email = developer.getEmail();
        response.phoneNumber = developer.getPhoneNumber();
        response.bio = developer.getBio();
        response.linkedInURL = developer.getLinkedInURL();
        response.gitHubURL = developer.getGitHubURL();
        response.createdAt = developer.getCreatedAt();
        response.updatedAt = developer.getUpdatedAt();

        if (developer.getSkills() != null) {
            for (Skill skill : developer.getSkills()) {
                response.skills.add(skill.getName());
            }
        }
        return response;
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public List<String> getSkills() {
        return skills;
    }

    public String getLinkedInURL() {
        return linkedInURL;
    }

    public String getGitHubURL() {
        return gitHubURL;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
