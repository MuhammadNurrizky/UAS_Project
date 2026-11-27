package com.uasscheduleai.scheduleai.entity;

import jakarta.persistence.*;
import java.time.LocalTime;

@Entity
@Table(name = "schedule_items", indexes = @Index(name = "idx_item_plan_start", columnList = "daily_plan_id,start_time"))
public class ScheduleItem {
    public enum Priority { LOW, MEDIUM, HIGH }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "daily_plan_id", nullable = false)
    private DailyPlan dailyPlan;
    @Column(nullable = false, length = 200)
    private String title;
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;
    @Column(nullable = false)
    private LocalTime endTime;
    @Column(nullable = false, length = 100)
    private String category;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private Priority priority;
    @Column(length = 5000)
    private String notes;

    protected ScheduleItem() {}
    public ScheduleItem(DailyPlan dailyPlan) { this.dailyPlan = dailyPlan; }
    public void update(String title, LocalTime startTime, LocalTime endTime,
                       String category, Priority priority, String notes) {
        this.title = title; this.startTime = startTime; this.endTime = endTime;
        this.category = category; this.priority = priority; this.notes = notes;
    }
    public Long getId() { return id; }
    public DailyPlan getDailyPlan() { return dailyPlan; }
    public String getTitle() { return title; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public String getCategory() { return category; }
    public Priority getPriority() { return priority; }
    public String getNotes() { return notes; }
}
