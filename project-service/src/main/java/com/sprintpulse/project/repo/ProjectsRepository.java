package com.sprintpulse.project.repo;

import com.sprintpulse.project.domain.Project;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectsRepository extends JpaRepository<Project, Long> {
    boolean existsByProjectKeyIgnoreCase(String key);
}