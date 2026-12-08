package com.devconnect.DevConnect.service.Impl;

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
        return developerRepository.findAll();
    }

    @Override
    public Developer getDeveloperById(Long developerId) { 
        Optional<Developer> developer = developerRepository.findById(developerId);
        return developer.orElse(null);
    }

    @Override
    public List<Developer> getDevelopersBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill);
    }

    @Override
    public Developer createDeveloper(Developer newDeveloper) {

        // Friendly pre-check; the unique constraints on the columns are the real guarantee.
        // One query instead of two: is this email OR phone number already taken?
        if (developerRepository.existsByEmailOrPhoneNumber(
                newDeveloper.getEmail(), newDeveloper.getPhoneNumber())) {
            return null;
        }

        // Skills are now rows in the skills table. Reuse a skill that already exists
        // (matched by name) instead of creating "Java" again for every developer.
        List<Skill> requested = new ArrayList<>();
        if (newDeveloper.getSkills() != null) {
            requested.addAll(newDeveloper.getSkills());
        }
        requested.add(new Skill("JavaScript", null));
        requested.add(new Skill("Python", null));
        requested.add(new Skill("Numpy", null));

        newDeveloper.addSkills(new ArrayList<>());   // makes sure the list exists (null if none were sent)
        newDeveloper.getSkills().clear();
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

    @Override
    public Developer getDeveloperByEmail(String email) {
        if (email == null) return null;
        return developerRepository.findByEmail(email).orElse(null);
    }

    @Override
    public Developer getDeveloperByPhone(String phoneNo) {
        if (phoneNo == null) return null;
        return developerRepository.findByPhoneNumber(phoneNo).orElse(null);
    }

    private Skill getOrCreateSkill(Skill skill) {
        return skillRepository.findByNameIgnoreCase(skill.getName())
                .orElseGet(() -> skillRepository.save(skill));
    }

}
