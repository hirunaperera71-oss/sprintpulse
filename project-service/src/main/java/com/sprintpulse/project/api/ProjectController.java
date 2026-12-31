package com.sprintpulse.project.api;
import com.sprintpulse.project.domain.Project;
import com.sprintpulse.project.repo.ProjectsRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api/v1/projects")
public class ProjectController {
 private final ProjectsRepository repo; public ProjectController(ProjectsRepository r){repo=r;}
 public record Request(@NotBlank @Size(max=120) String name,@NotBlank @Pattern(regexp="[A-Z][A-Z0-9]{1,9}") String projectKey,@Size(max=1000) String description){}
 public record View(Long id,String name,String projectKey,String description,String status,String ownerEmail){
  static View of(Project p){return new View(p.getId(),p.getName(),p.getProjectKey(),p.getDescription(),p.getStatus(),p.getOwnerEmail());}}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public View create(@Valid @RequestBody Request b,@AuthenticationPrincipal Jwt jwt){
  if(repo.existsByProjectKeyIgnoreCase(b.projectKey()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Project key already exists");
  return View.of(repo.save(new Project(b.name().trim(),b.projectKey().toUpperCase(),b.description(),jwt.getSubject())));
 }
 @GetMapping public List<View> list(){return repo.findAll().stream().map(View::of).toList();}
 @GetMapping("/{id}") public View get(@PathVariable Long id){return View.of(find(id));}
 @PutMapping("/{id}") public View update(@PathVariable Long id,@Valid @RequestBody Request b){
  Project p=find(id);p.update(b.name().trim(),b.description(),null);return View.of(repo.save(p));}
 private Project find(Long id){return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Project not found"));}
}


