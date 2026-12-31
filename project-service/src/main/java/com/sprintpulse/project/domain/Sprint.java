package com.sprintpulse.project.domain;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity @Table(name="sprints",uniqueConstraints=@UniqueConstraint(columnNames={"project_id","name"}))
public class Sprint {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="project_id") private Project project;
 @Column(nullable=false,length=100) private String name;
 @Column(length=1000) private String goal;
 @Column(nullable=false) private LocalDate startDate;
 @Column(nullable=false) private LocalDate endDate;
 @Column(nullable=false,length=20) private String status="PLANNED";
 protected Sprint(){}
 public Sprint(Project p,String n,String g,LocalDate s,LocalDate e){project=p;name=n;goal=g;startDate=s;endDate=e;}
 public Long getId(){return id;} public Project getProject(){return project;} public String getName(){return name;}
 public String getGoal(){return goal;} public LocalDate getStartDate(){return startDate;} public LocalDate getEndDate(){return endDate;} public String getStatus(){return status;}
 public void update(String n,String g,LocalDate s,LocalDate e){name=n;goal=g;startDate=s;endDate=e;}
}

