package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // Derived query: Spring reads the name. "Owner_DeveloperId" = project.owner.developerId
    // SELECT COUNT(*) > 0 FROM projects p JOIN developers d ... WHERE LOWER(title) = LOWER(?) AND owner = ?
    boolean existsByProjectTitleIgnoreCaseAndOwner_DeveloperId(String projectTitle, Long ownerId);

    // Same check for PUT/PATCH: another project (id != ?) of this owner already has the title
    boolean existsByProjectTitleIgnoreCaseAndOwner_DeveloperIdAndProjectIdNot(
            String projectTitle, Long ownerId, Long projectId);

    // JPQL: projects whose tech stack contains a skill with this name (case insensitive)
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s WHERE LOWER(s.name) = LOWER(:skill)")
    List<Project> findByTechStackSkill(@Param("skill") String skill);

    // JPQL: a developer's projects = ones they own OR are a member of
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m " +
            "WHERE p.owner.developerId = :developerId OR m.developer.developerId = :developerId")
    List<Project> findAllForDeveloper(@Param("developerId") Long developerId);
}
