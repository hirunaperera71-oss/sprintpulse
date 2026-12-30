package com.sprintpulse.project.repo;
import com.sprintpulse.project.domain.*;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public class Repositories {
 private Repositories(){}
 public interface Projects extends JpaRepository<Project,Long>{boolean existsByProjectKeyIgnoreCase(String key);}
 public interface Sprints extends JpaRepository<Sprint,Long>{List<Sprint> findByProjectIdOrderByStartDateDesc(Long projectId);}
 public interface Tasks extends JpaRepository<Task,Long>{List<Task> findByProjectIdOrderByIdDesc(Long projectId); List<Task> findByProjectIdAndStatusIgnoreCaseOrderByIdDesc(Long projectId,String status);}
}
