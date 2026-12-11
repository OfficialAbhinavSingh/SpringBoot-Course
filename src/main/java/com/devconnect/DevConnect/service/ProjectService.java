package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;

import java.util.List;

public interface ProjectService {

    public List<ProjectResponseDTO> getAllProjects();

    // null when the project does not exist
    public ProjectResponseDTO getProjectById(Long id);

    public List<ProjectResponseDTO> getProjectsBySkill(String skill);

    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long id);

    // null when the owner already has a project with the same title
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request);

    // null when the project does not exist
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO request);

    // null when the project does not exist
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request);
}
