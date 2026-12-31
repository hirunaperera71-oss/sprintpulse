package com.sprintpulse.project.api;
import com.sprintpulse.project.domain.*;
import com.sprintpulse.project.repo.ProjectsRepository;
import com.sprintpulse.project.repo.SprintsRepository;
import com.sprintpulse.project.repo.TasksRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api/v1/projects/{projectId}/tasks")
public class TaskController {
 private final ProjectsRepository ProjectsRepository;private final SprintsRepository SprintsRepository;private final TasksRepository TasksRepository;
 public TaskController(ProjectsRepository p,SprintsRepository s,TasksRepository t){ProjectsRepository=p;SprintsRepository=s;TasksRepository=t;}
 public record Request(@NotBlank @Size(max=180) String title,@Size(max=2000) String description,
  @Pattern(regexp="TASK|BUG|STORY|EPIC") String type,@Pattern(regexp="TODO|IN_PROGRESS|IN_REVIEW|DONE") String status,
  @Pattern(regexp="LOW|MEDIUM|HIGH|URGENT") String priority,@Email String assigneeEmail,LocalDate dueDate,
  @Min(0) @Max(100) Integer storyPoints,Long sprintId){}
 public record View(Long id,Long projectId,Long sprintId,String title,String description,String type,String status,String priority,String assigneeEmail,LocalDate dueDate,Integer storyPoints){
  static View of(Task t){return new View(t.getId(),t.getProject().getId(),t.getSprint()==null?null:t.getSprint().getId(),t.getTitle(),t.getDescription(),t.getType(),t.getStatus(),t.getPriority(),t.getAssigneeEmail(),t.getDueDate(),t.getStoryPoints());}}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public View create(@PathVariable Long projectId,@Valid @RequestBody Request b){
  Project p=project(projectId);return View.of(TasksRepository.save(new Task(p,sprint(projectId,b.sprintId()),b.title().trim(),b.description(),v(b.type(),"TASK"),v(b.priority(),"MEDIUM"),b.assigneeEmail(),b.dueDate(),b.storyPoints()==null?0:b.storyPoints())));}
 @GetMapping public List<View> list(@PathVariable Long projectId,@RequestParam(required=false) String status){
  project(projectId);List<Task> rows=status==null?TasksRepository.findByProjectIdOrderByIdDesc(projectId):TasksRepository.findByProjectIdAndStatusIgnoreCaseOrderByIdDesc(projectId,status);
  return rows.stream().map(View::of).toList();}
 @GetMapping("/{taskId}") public View get(@PathVariable Long projectId,@PathVariable Long taskId){return View.of(task(projectId,taskId));}
 @PutMapping("/{taskId}") public View update(@PathVariable Long projectId,@PathVariable Long taskId,@Valid @RequestBody Request b){
  Task t=task(projectId,taskId);t.update(b.title().trim(),b.description(),v(b.type(),"TASK"),v(b.status(),"TODO"),v(b.priority(),"MEDIUM"),b.assigneeEmail(),b.dueDate(),b.storyPoints()==null?0:b.storyPoints(),sprint(projectId,b.sprintId()));
  return View.of(TasksRepository.save(t));}
 @DeleteMapping("/{taskId}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long projectId,@PathVariable Long taskId){TasksRepository.delete(task(projectId,taskId));}
 private Project project(Long id){return ProjectsRepository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Project not found"));}
 private Task task(Long pid,Long tid){project(pid);return TasksRepository.findById(tid).filter(t->t.getProject().getId().equals(pid)).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Task not found"));}
 private Sprint sprint(Long pid,Long sid){if(sid==null)return null;return SprintsRepository.findById(sid).filter(s->s.getProject().getId().equals(pid)).orElseThrow(()->new ResponseStatusException(HttpStatus.BAD_REQUEST,"Sprint does not belong to project"));}
 private String v(String x,String d){return x==null||x.isBlank()?d:x;}
}

