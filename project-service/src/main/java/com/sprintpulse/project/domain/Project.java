package com.sprintpulse.project.domain;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="projects")
public class Project {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=120) private String name;
 @Column(nullable=false,unique=true,length=30) private String projectKey;
 @Column(length=1000) private String description;
 @Column(nullable=false,length=20) private String status="ACTIVE";
 @Column(nullable=false,length=254) private String ownerEmail;
 @Column(nullable=false) private Instant createdAt=Instant.now();
 protected Project(){}
 public Project(String name,String key,String description,String owner){this.name=name;this.projectKey=key;this.description=description;this.ownerEmail=owner;}
 public Long getId(){return id;} public String getName(){return name;} public String getProjectKey(){return projectKey;}
 public String getDescription(){return description;} public String getStatus(){return status;} public String getOwnerEmail(){return ownerEmail;}
 public void update(String n,String d,String s){name=n;description=d;if(s!=null)status=s;}
}

