package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    // Data now lives in PostgreSQL; the repository replaces the in-memory map and counter.
    private final DeveloperRepository developerRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository) {
        this.developerRepository = developerRepository;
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

        newDeveloper.addSkill("JavaScript");
        newDeveloper.addSkill("Python");
        newDeveloper.addSkill("Numpy");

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

}
