package com.sprintpulse.project.repo;

import com.sprintpulse.project.domain.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TasksRepository extends JpaRepository<Task, Long> {
    List<Task> findByProjectIdOrderByIdDesc(Long projectId);
    List<Task> findByProjectIdAndStatusIgnoreCaseOrderByIdDesc(Long projectId, String status);
}