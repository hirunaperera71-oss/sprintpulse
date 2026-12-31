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
@RestController @RequestMapping("/api/v1/projects/{projectId}/sprints")
public class SprintController {
 private final ProjectsRepository ProjectsRepository;private final SprintsRepository SprintsRepository;
 public SprintController(ProjectsRepository p,SprintsRepository s){ProjectsRepository=p;SprintsRepository=s;}
 public record Request(@NotBlank @Size(max=100) String name,@Size(max=1000) String goal,@NotNull LocalDate startDate,@NotNull LocalDate endDate){}
 public record View(Long id,Long projectId,String name,String goal,LocalDate startDate,LocalDate endDate,String status){
  static View of(Sprint s){return new View(s.getId(),s.getProject().getId(),s.getName(),s.getGoal(),s.getStartDate(),s.getEndDate(),s.getStatus());}}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public View create(@PathVariable Long projectId,@Valid @RequestBody Request b){
  Project p=project(projectId);dates(b);return View.of(SprintsRepository.save(new Sprint(p,b.name().trim(),b.goal(),b.startDate(),b.endDate())));}
 @GetMapping public List<View> list(@PathVariable Long projectId){project(projectId);return SprintsRepository.findByProjectIdOrderByStartDateDesc(projectId).stream().map(View::of).toList();}
 @PutMapping("/{sprintId}") public View update(@PathVariable Long projectId,@PathVariable Long sprintId,@Valid @RequestBody Request b){
  project(projectId);dates(b);Sprint s=SprintsRepository.findById(sprintId).filter(x->x.getProject().getId().equals(projectId)).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Sprint not found"));
  s.update(b.name().trim(),b.goal(),b.startDate(),b.endDate());return View.of(SprintsRepository.save(s));}
 private Project project(Long id){return ProjectsRepository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Project not found"));}
 private void dates(Request b){if(b.endDate().isBefore(b.startDate()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"endDate must not be before startDate");}
}

