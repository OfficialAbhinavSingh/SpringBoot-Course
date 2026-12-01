package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProjectServiceImpl implements ProjectService {

    // ─── In-Memory Storage ────────────────────────────────────────
    // Same idea as DeveloperServiceImpl: thread-safe map + thread-safe id counter.
    // WARNING: All data is lost when the server restarts!
    private final Map<Long, Project> projectStore = new ConcurrentHashMap<>();
    private final AtomicLong counter = new AtomicLong(1);

    @Override
    public Project createProject(Project newProject) {
        newProject.setId(counter.getAndIncrement());
        if (newProject.getStatus() == null) {
            newProject.setStatus(ProjectStatus.OPEN);
        }
        projectStore.put(newProject.getId(), newProject);

        return newProject;
    }

    @Override
    public List<Project> getAllProjects() {
        return new ArrayList<>(projectStore.values());
    }

    @Override
    public List<Project> getProjectsBySkill(String skill) {

        List<Project> projectsWithSkill = new ArrayList<>();

        for (Project project : projectStore.values()) {
            for (String projectSkill : project.getTechStack()) {
                // "java", "Java" and "JAVA" should all match
                if (projectSkill.equalsIgnoreCase(skill)) {
                    projectsWithSkill.add(project);
                    break;
                }
            }
        }
        return projectsWithSkill;
    }

    @Override
    public Project getProjectById(Long projectId) {
        // null means "not found"; the controller turns that into a 404
        return projectStore.get(projectId);
    }

    @Override
    public List<Project> getAllProjectsForDeveloper(Long developerId) {

        List<Project> developerProjects = new ArrayList<>();

        for (Project project : projectStore.values()) {
            if (developerId.equals(project.getOwnerId())) {
                developerProjects.add(project);
            }
        }
        return developerProjects;
    }

    @Override
    public Project updateProject(Long projectId, Project updatedProject) {
        Project existingProject = projectStore.get(projectId);

        if (existingProject == null) {
            return null;
        }

        // Only change the fields that were sent in the request body.
        // id and createdAt never change.
        if (updatedProject.getTitle() != null) {
            existingProject.setTitle(updatedProject.getTitle());
        }
        if (updatedProject.getDescription() != null) {
            existingProject.setDescription(updatedProject.getDescription());
        }
        if (updatedProject.getStatus() != null) {
            existingProject.setStatus(updatedProject.getStatus());
        }
        if (updatedProject.getOwnerId() != null) {
            existingProject.setOwnerId(updatedProject.getOwnerId());
        }
        if (!updatedProject.getTechStack().isEmpty()) {
            existingProject.setTechStack(updatedProject.getTechStack());
        }

        return existingProject;
    }

}
