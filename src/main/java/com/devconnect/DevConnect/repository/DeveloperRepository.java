package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

// JpaRepository<Developer, Long> = repository for the Developer entity whose @Id is a Long.
// Spring generates the implementation at startup: save, findById, findAll, deleteById, ...
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    // This is called "Query Method Derivation":
    // Spring reads the method name and writes the SQL for us.

    /**
     * Derived query: SELECT * FROM developers WHERE email = ?
     * Spring parses: findBy → WHERE, Email → email column
     */
    Optional<Developer> findByEmail(String email);

    /**
     * SELECT * FROM developers WHERE phone_number = ?
     */
    Optional<Developer> findByPhoneNumber(String phoneNumber);

    /**
     * SELECT COUNT(*) FROM developers WHERE email = ? OR phone_number = ?
     */
    public boolean existsByEmailOrPhoneNumber(String email, String phoneNumber);


    // Custom JPQL query: works on the entity (Developer) and its fields, not on table names.
    // skills lives in the separate developer_skills table, so we JOIN to it.
    // DISTINCT stops a developer showing up twice; LOWER makes "java" match "Java".
    @Query("SELECT DISTINCT d FROM Developer d " +
            "JOIN d.skills s WHERE LOWER(s) = LOWER(:skill)")
    public List<Developer> getDeveloperBySkill(@Param("skill") (String skill);

}
