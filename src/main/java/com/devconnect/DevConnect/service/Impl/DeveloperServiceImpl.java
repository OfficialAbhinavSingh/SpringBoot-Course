package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// @Transactional keeps the Hibernate session open while we map entities to DTOs,
// so lazy collections (skills, projectsOwned) can be read without a LazyInitializationException.
@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository) {
        this.developerRepository = developerRepository;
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
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        Developer developer = developerRepository.findByIdWithSkills(developerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Developer", "id", developerId
                ));

        return DeveloperResponseDTO.from(developer);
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
                createDeveloperRequestDTO.getEmail(), createDeveloperRequestDTO.getPhoneNumber())) {
            throw new DuplicateResourceException(
                    "Developer", "email or phone", createDeveloperRequestDTO.getEmail());
        }

        // DTO -> entity: copy only the fields a client is allowed to set.
        Developer newDeveloper = new Developer();
        newDeveloper.setName(createDeveloperRequestDTO.getName());
        newDeveloper.setEmail(createDeveloperRequestDTO.getEmail());
        newDeveloper.setPhoneNumber(createDeveloperRequestDTO.getPhoneNumber());
        newDeveloper.setBio(createDeveloperRequestDTO.getBio());
        newDeveloper.setLinkedInURL(createDeveloperRequestDTO.getLinkedInUrl());
        newDeveloper.setGitHubURL(createDeveloperRequestDTO.getGithubUrl());
        newDeveloper.setYearsOfExperience(createDeveloperRequestDTO.getYearsOfExperience());

        try {
            // entity -> response DTO
            return DeveloperResponseDTO.from(developerRepository.save(newDeveloper));
        } catch (DataIntegrityViolationException e) {
            // two requests with the same email/phone raced past the pre-check
            throw new DuplicateResourceException(
                    "Developer", "email or phone", createDeveloperRequestDTO.getEmail());
        }
    }

}
