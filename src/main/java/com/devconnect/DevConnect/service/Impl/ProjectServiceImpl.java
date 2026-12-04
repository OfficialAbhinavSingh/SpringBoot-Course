package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProjectServiceImpl implements ProjectService {

    // In-memory storage: thread-safe map + thread-safe id counter.
    // WARNING: all data is lost when the server restarts (until PostgreSQL is wired in).
    private final Map<Long, Project> projectStore = new ConcurrentHashMap<>();
    private final AtomicLong counter = new AtomicLong(1);

    @Override
    public List<Project> getAllProjects() {
        return new ArrayList<>(projectStore.values());
    }

    @Override
    public Project getProjectById(Long id) {
        // null means "not found"; the controller turns that into a 404
        return projectStore.get(id);
    }

    @Override
    public List<Project> getProjectsBySkill(String skill) {
        List<Project> result = new ArrayList<>();
        for (Project project : projectStore.values()) {
            if (project.getSkills() == null) continue;
            for (String s : project.getSkills()) {
                // "java", "Java" and "JAVA" should all match
                if (s.equalsIgnoreCase(skill)) {
                    result.add(project);
                    break;
                }
            }
        }
        return result;
    }

    @Override
    public List<Project> getProjectsByDeveloperId(Long id) {
        // a developer's projects = ones they own or are a member of
        List<Project> result = new ArrayList<>();
        for (Project project : projectStore.values()) {
            boolean isOwner = id.equals(project.getOwnerId());
            boolean isMember = project.getMembers() != null && project.getMembers().contains(id);
            if (isOwner || isMember) {
                result.add(project);
            }
        }
        return result;
    }

    @Override
    public Project createProject(Project project) {
        // null -> controller returns 409 CONFLICT (same title + owner already exists)
        for (Project existing : projectStore.values()) {
            if (existing.getProjectTitle() != null
                    && existing.getProjectTitle().equalsIgnoreCase(project.getProjectTitle())
                    && existing.getOwnerId() != null
                    && existing.getOwnerId().equals(project.getOwnerId())) {
                return null;
            }
        }
        project.setProjectId(counter.getAndIncrement());
        project.setCreatedAt(LocalDateTime.now());
        projectStore.put(project.getProjectId(), project);
        return project;
    }

    @Override
    public Project replaceProject(Long id, Project project) {
        Project existing = projectStore.get(id);
        if (existing == null) {
            return null;
        }
        // PUT replaces everything except the id and createdAt
        project.setProjectId(id);
        project.setCreatedAt(existing.getCreatedAt());
        projectStore.put(id, project);
        return project;
    }

    @Override
    public Project updateProject(Long id, Map<String, Object> updatedValues) {
        Project existing = projectStore.get(id);
        if (existing == null) {
            return null;
        }
        // PATCH changes only the fields present in the body. id and createdAt never change.
        updatedValues.forEach((key, value) -> {
            switch (key) {
                case "projectTitle" -> existing.setProjectTitle((String) value);
                case "description" -> existing.setDescription((String) value);
                case "githubUrl" -> existing.setGithubUrl((String) value);
                case "ownerId" -> existing.setOwnerId(value == null ? null : ((Number) value).longValue());
                case "skills" -> existing.setSkills(toStringList(value));
                case "members" -> existing.setMembers(toLongList(value));
                default -> { /* ignore unknown fields */ }
            }
        });
        return existing;
    }

    private List<String> toStringList(Object value) {
        List<String> list = new ArrayList<>();
        if (value instanceof List<?> items) {
            for (Object item : items) list.add(String.valueOf(item));
        }
        return list;
    }

    private List<Long> toLongList(Object value) {
        List<Long> list = new ArrayList<>();
        if (value instanceof List<?> items) {
            for (Object item : items) list.add(((Number) item).longValue());
        }
        return list;
    }
}
