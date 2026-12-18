package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * Turns skill NAMES from a request DTO into shared Skill rows.
 * Used by both the Developer and the Project service so the rule lives in one place:
 * reuse a skill by name (case-insensitive), create it when new, never return duplicates.
 */
@Component
public class SkillResolver {

    private final SkillRepository skillRepository;

    public SkillResolver(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    public List<Skill> resolve(List<String> skillNames) {
        List<Skill> skills = new ArrayList<>();
        if (skillNames == null) {
            return skills;
        }
        for (String name : new LinkedHashSet<>(skillNames)) {
            if (name == null || name.isBlank()) {
                continue;
            }
            String trimmed = name.trim();
            Skill skill = skillRepository.findByNameIgnoreCase(trimmed)
                    .orElseGet(() -> skillRepository.save(new Skill(trimmed, "General")));
            if (!skills.contains(skill)) {
                skills.add(skill);
            }
        }
        return skills;
    }
}
