package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.model.Project;

import java.util.List;

public interface ProjectService {

    public Project createProject(Project newProject);

    public List<Project> getAllProjects();

    public List<Project> getProjectsBySkill(String skill);

    public Project getProjectById(Long projectId);

    public List<Project> getAllProjectsForDeveloper(Long developerId);

    public Project updateProject(Long projectId, Project updatedProject);

}
