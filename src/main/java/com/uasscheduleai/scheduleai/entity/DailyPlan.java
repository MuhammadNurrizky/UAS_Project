package com.uasscheduleai.scheduleai.entity;

import jakarta.persistence.*;
import java.time.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "daily_plans", uniqueConstraints = @UniqueConstraint(name = "uk_daily_plan_date", columnNames = "plan_date"))
public class DailyPlan {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "plan_date", nullable = false)
    private LocalDate date;
    @Column(nullable = false, length = 200)
    private String title;
    @Column(length = 5000)
    private String notes;
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @OneToMany(mappedBy = "dailyPlan", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("startTime ASC, id ASC")
    private List<ScheduleItem> items = new ArrayList<>();
    @OneToMany(mappedBy = "dailyPlan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AiRecommendation> recommendations = new ArrayList<>();

    protected DailyPlan() {}
    public DailyPlan(LocalDate date, String title, String notes) { update(date, title, notes); }
    @PrePersist
    void onCreate() { createdAt = Instant.now(); }
    public void update(LocalDate date, String title, String notes) {
        this.date = date; this.title = title; this.notes = notes;
    }
    public Long getId() { return id; }
    public LocalDate getDate() { return date; }
    public String getTitle() { return title; }
    public String getNotes() { return notes; }
    public Instant getCreatedAt() { return createdAt; }
    public List<ScheduleItem> getItems() { return items; }
}
