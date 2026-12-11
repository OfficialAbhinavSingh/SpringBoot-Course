package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Skill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SkillRepository extends JpaRepository<Skill, Long> {

    // SELECT * FROM skills WHERE LOWER(name) = LOWER(?)
    Optional<Skill> findByNameIgnoreCase(String name);

    // SELECT * FROM skills WHERE category = ?
    List<Skill> findByCategory(String category);

    // SELECT COUNT(*) > 0 FROM skills WHERE LOWER(name) = LOWER(?)
    boolean existsByNameIgnoreCase(String name);
}
