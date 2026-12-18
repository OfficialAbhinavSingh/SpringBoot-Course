package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/api/v1/developers")
@RestController
public class DeveloperController {

    DeveloperService developerService;

    public DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }

    @GetMapping
    public ResponseEntity<List<DeveloperResponseDTO>> getDevelopers() {
        List<DeveloperResponseDTO> allDevelopers = developerService.getAllDevelopers();

        if(allDevelopers == null || allDevelopers.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(allDevelopers);
    }

    // A missing id makes the service throw ResourceNotFoundException -> GlobalExceptionHandler -> 404
    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> getDeveloperById(@PathVariable Long id) {
        return ResponseEntity.ok(developerService.getDeveloperById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<DeveloperResponseDTO>> getDeveloperBySkill(
            @RequestParam String skill,
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "10") int count) {

        List<DeveloperResponseDTO> developers = developerService.getDevelopersBySkill(skill);
        if(developers == null || developers.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(developers);
    }

    // A duplicate email/phone makes the service throw DuplicateResourceException -> 409
    @PostMapping
    public ResponseEntity<DeveloperResponseDTO> createDeveloper(
            @Valid @RequestBody CreateDeveloperRequestDTO createDeveloperRequestDTO) {

        DeveloperResponseDTO response = developerService.createDeveloper(createDeveloperRequestDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // PUT replaces the whole developer; 404 if missing, 409 if email/phone belongs to someone else
    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> replaceDeveloper(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDeveloperRequestDTO updateDeveloperRequestDTO) {

        return ResponseEntity.ok(developerService.replaceDeveloper(id, updateDeveloperRequestDTO));
    }

    // PATCH changes only the fields that were sent
    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> updateDeveloper(
            @PathVariable Long id,
            @Valid @RequestBody PatchDeveloperRequestDTO patchDeveloperRequestDTO) {

        return ResponseEntity.ok(developerService.updateDeveloper(id, patchDeveloperRequestDTO));
    }
}
