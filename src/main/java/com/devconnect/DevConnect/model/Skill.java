package com.devconnect.DevConnect.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "skills",
        uniqueConstraints = @UniqueConstraint(columnNames = "name", name = "uk_skills_name"))
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;         // e.g. "Java", "Spring Boot", "React"

    @Column(length = 50)
    private String category;     // e.g. "Backend", "Frontend", "Database"

    // Inverse side of the many-to-many with Developer (Developer owns the join table).
    // @JsonIgnore stops infinite recursion: Developer -> skills -> Skill -> developers -> ...
    @ManyToMany(mappedBy = "skills")
    @JsonIgnore
    private List<Developer> developers = new ArrayList<>();

    public Skill() {}

    public Skill(String name, String category) {
        this.name = name;
        this.category = category;
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }
    public void setCategory(String category) {
        this.category = category;
    }

    public List<Developer> getDevelopers() {
        return developers;
    }
}
