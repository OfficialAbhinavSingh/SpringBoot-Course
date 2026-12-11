package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

// @Transactional keeps the Hibernate session open while we map entities to DTOs,
// so lazy collections (skills) can be read without a LazyInitializationException.
@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        // JOIN FETCH: developers and their skills in one query (avoids N+1)
        return developerRepository.findAllWithSkills().stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DeveloperResponseDTO> getDeveloperById(Long developerId) {
        return developerRepository.findByIdWithSkills(developerId)
                .map(DeveloperResponseDTO::from);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill).stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    public DeveloperResponseDTO createDeveloper(
            CreateDeveloperRequestDTO createDeveloperRequestDTO
    ) {
        // Friendly pre-check; the unique constraints on the columns are the real guarantee.
        if (developerRepository.existsByEmailOrPhoneNumber(
                createDeveloperRequestDTO.getEmail(),
                createDeveloperRequestDTO.getPhoneNumber())) {
            return null;
        }

        // DTO -> entity: copy only the fields a client is allowed to set.
        Developer newDeveloper = new Developer(
                createDeveloperRequestDTO.getName(),
                createDeveloperRequestDTO.getEmail(),
                createDeveloperRequestDTO.getPhoneNumber());
        newDeveloper.setBio(createDeveloperRequestDTO.getBio());
        newDeveloper.setGitHubURL(createDeveloperRequestDTO.getGithubUrl());
        newDeveloper.setLinkedInURL(createDeveloperRequestDTO.getLinkedInUrl());

        // Every new developer starts with these skills (shared rows in the skills table).
        for (String skillName : List.of("React", "Java", "JavaScript", "Python", "Numpy")) {
            newDeveloper.addSkill(getOrCreateSkill(skillName));
        }

        try {
            // entity -> response DTO
            return DeveloperResponseDTO.from(developerRepository.save(newDeveloper));
        } catch (DataIntegrityViolationException e) {
            // two requests with the same email/phone raced past the pre-check
            return null;
        }
    }

    // Reuse a skill that already exists (matched by name); create it only if it is new.
    private Skill getOrCreateSkill(String name) {
        return skillRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> skillRepository.save(new Skill(name, "General")));
    }

}
