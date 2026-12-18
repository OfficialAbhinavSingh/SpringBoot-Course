package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectMemberRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import com.devconnect.DevConnect.service.SkillResolver;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// @Transactional keeps the Hibernate session open while we map entities to DTOs,
// so lazy fields (techStack, owner) can be read without a LazyInitializationException.
@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              ProjectMemberRepository projectMemberRepository,
                              DeveloperRepository developerRepository,
                              SkillResolver skillResolver) {
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return toResponses(projectRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) {
        return toResponse(findProject(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return toResponses(projectRepository.findByTechStackSkill(skill));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long id) {
        // unknown developer -> 404, so it is not confused with "developer has no projects"
        if (!developerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Developer", "id", id);
        }
        return toResponses(projectRepository.findAllForDeveloper(id));
    }

    @Override
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {

        Developer owner = developerRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Developer", "id", request.getOwnerId()));

        // same title for the same owner -> 409
        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwner_DeveloperId(
                request.getProjectTitle(), owner.getDeveloperId())) {
            throw new DuplicateResourceException(
                    "Project", "title", request.getProjectTitle());
        }

        // DTO -> entity: copy only the fields a client is allowed to set.
        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setGithubUrl(request.getGithubUrl());
        project.setOwner(owner);
        project.setTechStack(skillResolver.resolve(request.getSkills()));

        Project saved = projectRepository.save(project);

        // the owner is also the first member of their project, with the OWNER role
        projectMemberRepository.save(new ProjectMember(owner, saved, ProjectMemberRole.OWNER));

        return toResponse(saved);
    }

    @Override
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO request) {
        Project project = findProject(id);
        checkTitleFree(project, request.getProjectTitle());

        // PUT replaces every editable field; id, owner and createdAt stay.
        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setGithubUrl(request.getGithubUrl());
        replaceTechStack(project, request.getSkills());

        return toResponse(projectRepository.save(project));
    }

    @Override
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request) {
        Project project = findProject(id);
        checkTitleFree(project, request.getProjectTitle());

        // PATCH changes only the fields that were sent (not null).
        if (request.getProjectTitle() != null) {
            project.setProjectTitle(request.getProjectTitle());
        }
        if (request.getDescription() != null) {
            project.setDescription(request.getDescription());
        }
        if (request.getGithubUrl() != null) {
            project.setGithubUrl(request.getGithubUrl());
        }
        if (request.getSkills() != null) {
            replaceTechStack(project, request.getSkills());
        }

        return toResponse(projectRepository.save(project));
    }

    // ─── helpers ──────────────────────────────────────────────────

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
    }

    private ProjectResponseDTO toResponse(Project project) {
        return ProjectResponseDTO.from(project, projectMemberRepository.countByProject(project));
    }

    private List<ProjectResponseDTO> toResponses(List<Project> projects) {
        return projects.stream().map(this::toResponse).toList();
    }

    // a new title must not clash with another project of the same owner (the project may keep its own)
    private void checkTitleFree(Project project, String newTitle) {
        if (newTitle != null && projectRepository
                .existsByProjectTitleIgnoreCaseAndOwner_DeveloperIdAndProjectIdNot(
                        newTitle, project.getOwner().getDeveloperId(), project.getProjectId())) {
            throw new DuplicateResourceException("Project", "title", newTitle);
        }
    }

    // Project.setTechStack() only appends, so to REPLACE we clear the list first.
    private void replaceTechStack(Project project, List<String> skillNames) {
        List<Skill> skills = skillResolver.resolve(skillNames);
        if (project.getTechStack() == null) {
            project.setTechStack(skills);
        } else {
            project.getTechStack().clear();
            project.getTechStack().addAll(skills);
        }
    }
}
