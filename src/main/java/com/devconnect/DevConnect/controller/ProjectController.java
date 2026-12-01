package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/api/v1/projects")
@RestController
public class ProjectController {

    ProjectService projectService;

    // Constructor injection: Spring passes in the ProjectServiceImpl bean
    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    // POST /api/v1/projects
    @PostMapping
    public ResponseEntity<Project> create(@RequestBody Project project) {
        Project newProject = projectService.createProject(project);

        return ResponseEntity.status(HttpStatus.CREATED).body(newProject);
    }

    // GET /api/v1/projects
    @GetMapping
    public List<Project> getAllProjects() {
        return projectService.getAllProjects();
    }

    // GET /api/v1/projects/search?skill=Java
    @GetMapping("/search")
    public List<Project> getProjectsBySkill(@RequestParam String skill) {
        return projectService.getProjectsBySkill(skill);
    }
}
