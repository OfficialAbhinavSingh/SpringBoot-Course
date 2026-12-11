package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {

    // SELECT * FROM project_members
    @Query("SELECT m FROM ProjectMember m")
    List<ProjectMember> findAllMembers();

    // SELECT COUNT(*) > 0 FROM project_members WHERE project_id = ? AND developer_id = ?
    boolean existsByProjectAndDeveloper(Project project, Developer developer);

    // SELECT COUNT(*) FROM project_members WHERE project_id = ?
    long countByProject(Project project);
}
