package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    // Data now lives in PostgreSQL; the repository replaces the in-memory map and counter.
    private final DeveloperRepository developerRepository;

    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<Developer> getAllDevelopers() {
        return developerRepository.findAllWithSkills();
    }

    @Override
    public Optional<Developer> getDeveloperById(Long developerId) {
        return developerRepository.findByIdWithSkills(developerId);
    }

    @Override
    public List<Developer> getDevelopersBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill);
    }

    @Override
    public Developer createDeveloper(CreateDeveloperRequest request) {

        // Friendly pre-check; the unique constraints on the columns are the real guarantee.
        // One query instead of two: is this email OR phone number already taken?
        if (developerRepository.existsByEmailOrPhoneNumber(
                request.getEmail(), request.getPhoneNumber())) {
            return null;
        }

        // DTO -> entity: copy only the fields a client is allowed to set.
        Developer newDeveloper = new Developer(fullName(request), request.getEmail(), request.getPhoneNumber());
        newDeveloper.setBio(request.getBio());
        newDeveloper.setLinkedInURL(request.getLinkedInURL());
        newDeveloper.setGitHubURL(request.getGitHubURL());

        // Skills are now rows in the skills table. Reuse a skill that already exists
        // (matched by name) instead of creating "Java" again for every developer.
        List<Skill> requested = new ArrayList<>();
        for (String skillName : request.getSkills()) {
            requested.add(new Skill(skillName, null));
        }
        requested.add(new Skill("React", null));
        requested.add(new Skill("Java", null));
        requested.add(new Skill("JavaScript", null));
        requested.add(new Skill("Python", null));
        requested.add(new Skill("Numpy", null));

        for (Skill skill : requested) {
            Skill saved = getOrCreateSkill(skill);
            if (!newDeveloper.getSkills().contains(saved)) {
                newDeveloper.addSkill(saved);
            }
        }

        try {
            return developerRepository.save(newDeveloper);
        } catch (DataIntegrityViolationException e) {
            // two requests with the same email/phone raced past the pre-check
            return null;
        }
    }

    // The entity still stores one "name" column, so join the two DTO fields.
    private String fullName(CreateDeveloperRequest request) {
        String first = request.getFirstName() == null ? "" : request.getFirstName().trim();
        String last = request.getLastName() == null ? "" : request.getLastName().trim();
        return (first + " " + last).trim();
    }

    private Skill getOrCreateSkill(Skill skill) {
        return skillRepository.findByNameIgnoreCase(skill.getName())
                .orElseGet(() -> skillRepository.save(skill));
    }

}
