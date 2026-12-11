package com.devconnect.DevConnect.dto.developer;

import java.util.ArrayList;
import java.util.List;

/**
 * What a client is allowed to SEND when creating a developer.
 * It has no id, createdAt or updatedAt: the client must not decide those,
 * the server does. Skills arrive as plain names, e.g. ["Java", "React"].
 */
public class CreateDeveloperRequest {

    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String bio;
    private List<String> skills = new ArrayList<>();
    private String linkedInURL;
    private String gitHubURL;

    public CreateDeveloperRequest() {}

    public String getFirstName() {
        return firstName;
    }
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getBio() {
        return bio;
    }
    public void setBio(String bio) {
        this.bio = bio;
    }

    public List<String> getSkills() {
        return skills;
    }
    public void setSkills(List<String> skills) {
        this.skills = (skills == null) ? new ArrayList<>() : skills;
    }

    public String getLinkedInURL() {
        return linkedInURL;
    }
    public void setLinkedInURL(String linkedInURL) {
        this.linkedInURL = linkedInURL;
    }

    public String getGitHubURL() {
        return gitHubURL;
    }
    public void setGitHubURL(String gitHubURL) {
        this.gitHubURL = gitHubURL;
    }
}
