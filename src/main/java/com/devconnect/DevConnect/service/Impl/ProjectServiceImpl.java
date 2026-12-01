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

}
