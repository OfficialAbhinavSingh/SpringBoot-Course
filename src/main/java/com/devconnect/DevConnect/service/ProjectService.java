package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.model.Project;

import java.util.List;

public interface ProjectService {

    public Project createProject(Project newProject);

    public List<Project> getAllProjects();

    public List<Project> getProjectsBySkill(String skill);

}
