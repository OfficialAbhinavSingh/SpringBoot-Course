package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.PageResponseDTO;
import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.SkillResolver;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

// @Transactional keeps the Hibernate session open while we map entities to DTOs,
// so lazy collections (skills, projectsOwned) can be read without a LazyInitializationException.
@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;

    private final SkillResolver skillResolver;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillResolver skillResolver) {
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    // Only these fields may be sorted on: an unknown name would make Spring Data throw
    // PropertyReferenceException (a 500), and we do not want clients probing our columns.
    private static final Set<String> SORTABLE_FIELDS =
            Set.of("name", "email", "yearsOfExperience", "createdAt", "developerId");
    private static final int MAX_PAGE_SIZE = 100;

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<DeveloperResponseDTO> getAllDevelopers(
            int page, int size, String sortBy, String order) {

        if (page < 0) {
            throw new IllegalArgumentException("page must be 0 or more");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("size must be between 1 and " + MAX_PAGE_SIZE);
        }
        if (!SORTABLE_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException("sortBy must be one of " + SORTABLE_FIELDS);
        }
        if (!order.equalsIgnoreCase("asc") && !order.equalsIgnoreCase("desc")) {
            throw new IllegalArgumentException("order must be asc or desc");
        }

        Sort sort = order.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        // SELECT ... ORDER BY ? OFFSET page*size LIMIT size (+ one COUNT query for totalElements).
        // Skills are lazy; default_batch_fetch_size loads them for the whole page in one extra query.
        Page<Developer> developerPage = developerRepository.findAll(pageable);

        return PageResponseDTO.from(developerPage.map(DeveloperResponseDTO::from));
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
        newDeveloper.addSkills(skillResolver.resolve(createDeveloperRequestDTO.getSkills()));

        try {
            // entity -> response DTO
            return DeveloperResponseDTO.from(developerRepository.save(newDeveloper));
        } catch (DataIntegrityViolationException e) {
            // two requests with the same email/phone raced past the pre-check
            throw new DuplicateResourceException(
                    "Developer", "email or phone", createDeveloperRequestDTO.getEmail());
        }
    }

    @Override
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO request) {
        Developer developer = findDeveloper(developerId);
        checkEmailAndPhoneFree(developerId, request.getEmail(), request.getPhoneNumber());

        // PUT replaces every editable field; id, createdAt and project links stay.
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.replaceSkills(skillResolver.resolve(request.getSkills()));

        return saveAndMap(developer, request.getEmail());
    }

    @Override
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO request) {
        Developer developer = findDeveloper(developerId);
        checkEmailAndPhoneFree(developerId, request.getEmail(), request.getPhoneNumber());

        // PATCH changes only the fields that were sent (not null).
        if (request.getName() != null) {
            developer.setName(request.getName());
        }
        if (request.getEmail() != null) {
            developer.setEmail(request.getEmail());
        }
        if (request.getPhoneNumber() != null) {
            developer.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getBio() != null) {
            developer.setBio(request.getBio());
        }
        if (request.getGithubUrl() != null) {
            developer.setGitHubURL(request.getGithubUrl());
        }
        if (request.getLinkedInUrl() != null) {
            developer.setLinkedInURL(request.getLinkedInUrl());
        }
        if (request.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.getSkills() != null) {
            developer.replaceSkills(skillResolver.resolve(request.getSkills()));
        }

        return saveAndMap(developer, request.getEmail());
    }

    // ─── helpers ──────────────────────────────────────────────────

    // loads the developer together with skills (JOIN FETCH) so skills can be edited and mapped
    private Developer findDeveloper(Long developerId) {
        return developerRepository.findByIdWithSkills(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
    }

    // email/phone must not belong to a DIFFERENT developer (the developer itself may keep its own)
    private void checkEmailAndPhoneFree(Long developerId, String email, String phoneNumber) {
        if (email != null && developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)) {
            throw new DuplicateResourceException("Developer", "email", email);
        }
        if (phoneNumber != null && developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw new DuplicateResourceException("Developer", "phone", phoneNumber);
        }
    }

    // saveAndFlush so a unique-constraint race surfaces here as a 409 instead of at commit time
    private DeveloperResponseDTO saveAndMap(Developer developer, String emailForMessage) {
        try {
            return DeveloperResponseDTO.from(developerRepository.saveAndFlush(developer));
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateResourceException("Developer", "email or phone", emailForMessage);
        }
    }

}
