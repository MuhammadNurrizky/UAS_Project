package com.uasscheduleai.scheduleai.planner;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "recurring_schedules")
public class Schedule {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String title;
    private String notes;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private Recurrence recurrence = Recurrence.WEEKLY;
    @ElementCollection(fetch=FetchType.EAGER) @CollectionTable(name="schedule_days", joinColumns=@JoinColumn(name="schedule_id"))
    @Column(name="day_of_week") private Set<DayOfWeek> days = new LinkedHashSet<>();
    @Column(nullable=false) private LocalTime time;
    @Column(nullable=false) private LocalDate startDate;
    private LocalDateTime endDateTime;
    private Integer reminderMinutes;
    protected Schedule() {}
    public Schedule(String title,String notes,Recurrence recurrence,Set<DayOfWeek> days,LocalTime time,LocalDate startDate,Integer reminderMinutes){this.title=title;this.notes=notes;this.recurrence=recurrence;this.days=days==null?new LinkedHashSet<>():days;this.time=time;this.startDate=startDate;this.reminderMinutes=reminderMinutes;}
    public Long getId(){return id;} public String getTitle(){return title;} public String getNotes(){return notes;} public Recurrence getRecurrence(){return recurrence;} public Set<DayOfWeek> getDays(){return days;} public LocalTime getTime(){return time;} public LocalDate getStartDate(){return startDate;} public Integer getReminderMinutes(){return reminderMinutes;}
    public void update(String t,String n,Recurrence r,Set<DayOfWeek>d,LocalTime time,LocalDate start,Integer reminder){title=t;notes=n;recurrence=r;days=d==null?new LinkedHashSet<>():d;this.time=time;startDate=start;reminderMinutes=reminder;}
    public boolean occursOn(LocalDate date){if(recurrence==Recurrence.ONCE)return date.equals(startDate); if(date.isBefore(startDate))return false; return recurrence==Recurrence.DAILY || (recurrence==Recurrence.WEEKLY && days.contains(date.getDayOfWeek()));}
    public LocalDateTime getEndDateTime(){return endDateTime;}
    public void setEndDateTime(LocalDateTime endDateTime){this.endDateTime=endDateTime;}
    public LocalDateTime endsOn(LocalDate date){
        LocalDateTime start = date.atTime(time);
        return endDateTime == null ? start : start.plus(Duration.between(startDate.atTime(time), endDateTime));
    }
    public enum Recurrence { DAILY, WEEKLY, ONCE }
}
