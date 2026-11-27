package com.uasscheduleai.scheduleai.planner;

import jakarta.persistence.*;
import java.time.*;

@Entity
@Table(name="todos")
public class Todo {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String title;
 @Column(length=4000) private String notes;
 private LocalDateTime deadline;
 private Integer reminderMinutes;
 private boolean completed;
 protected Todo(){}
 public Todo(String title,String notes,LocalDateTime deadline,Integer reminder){this.title=title;this.notes=notes;this.deadline=deadline;this.reminderMinutes=reminder;}
 public Long getId(){return id;} public String getTitle(){return title;} public String getNotes(){return notes;} public LocalDateTime getDeadline(){return deadline;} public Integer getReminderMinutes(){return reminderMinutes;} public boolean isCompleted(){return completed;}
 public void update(String t,String n,LocalDateTime d,Integer r){title=t;notes=n;deadline=d;reminderMinutes=r;} public void complete(){completed=true;}
}
