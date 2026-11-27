package com.uasscheduleai.scheduleai.service;

import com.uasscheduleai.scheduleai.dto.ApiDtos.*;
import com.uasscheduleai.scheduleai.entity.AiRecommendation;
import com.uasscheduleai.scheduleai.repository.AiRecommendationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class RecommendationHistoryService {
    private final PlanService plans;
    private final AiRecommendationRepository recommendations;
    public RecommendationHistoryService(PlanService plans, AiRecommendationRepository recommendations) {
        this.plans = plans; this.recommendations = recommendations;
    }
    public List<RecommendationResponse> list(Long planId) {
        plans.requirePlan(planId);
        return recommendations.findByDailyPlanIdOrderByCreatedAtDescIdDesc(planId)
                .stream().map(RecommendationResponse::from).toList();
    }
    @Transactional
    public RecommendationResponse save(Long planId, String focus, String content, String model) {
        AiRecommendation recommendation = new AiRecommendation(plans.requirePlan(planId), focus, content, model);
        return RecommendationResponse.from(recommendations.saveAndFlush(recommendation));
    }
}
