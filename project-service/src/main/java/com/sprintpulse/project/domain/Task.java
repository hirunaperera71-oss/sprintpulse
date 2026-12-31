package com.sprintpulse.project.domain;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity @Table(name="tasks")
public class Task {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="project_id") private Project project;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="sprint_id") private Sprint sprint;
 @Column(nullable=false,length=180) private String title;
 @Column(length=2000) private String description;
 @Column(nullable=false,length=20) private String type="TASK";
 @Column(nullable=false,length=20) private String status="TODO";
 @Column(nullable=false,length=20) private String priority="MEDIUM";
 @Column(length=254) private String assigneeEmail;
 private LocalDate dueDate;
 @Column(nullable=false) private Integer storyPoints=0;
 protected Task(){}
 public Task(Project p,Sprint s,String t,String d,String ty,String pr,String a,LocalDate due,Integer points){
  project=p;sprint=s;title=t;description=d;type=ty;priority=pr;assigneeEmail=a;dueDate=due;storyPoints=points;
 }
 public Long getId(){return id;} public Project getProject(){return project;} public Sprint getSprint(){return sprint;}
 public String getTitle(){return title;} public String getDescription(){return description;} public String getType(){return type;}
 public String getStatus(){return status;} public String getPriority(){return priority;} public String getAssigneeEmail(){return assigneeEmail;}
 public LocalDate getDueDate(){return dueDate;} public Integer getStoryPoints(){return storyPoints;}
 public void update(String t,String d,String ty,String st,String pr,String a,LocalDate due,Integer pts,Sprint sp){
  title=t;description=d;type=ty;status=st;priority=pr;assigneeEmail=a;dueDate=due;storyPoints=pts;sprint=sp;
 }
}

