package com.uasscheduleai.scheduleai.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "ai_recommendations")
public class AiRecommendation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "daily_plan_id", nullable = false)
    private DailyPlan dailyPlan;
    @Column(length = 2000)
    private String focus;
    @Column(nullable = false, columnDefinition = "text")
    private String content;
    @Column(nullable = false, length = 100)
    private String model;
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected AiRecommendation() {}
    public AiRecommendation(DailyPlan plan, String focus, String content, String model) {
        this.dailyPlan = plan; this.focus = focus; this.content = content; this.model = model;
    }
    @PrePersist
    void onCreate() { createdAt = Instant.now(); }
    public Long getId() { return id; }
    public DailyPlan getDailyPlan() { return dailyPlan; }
    public String getFocus() { return focus; }
    public String getContent() { return content; }
    public String getModel() { return model; }
    public Instant getCreatedAt() { return createdAt; }
}
