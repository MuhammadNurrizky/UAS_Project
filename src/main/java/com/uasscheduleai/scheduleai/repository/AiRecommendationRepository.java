package com.uasscheduleai.scheduleai.repository;

import com.uasscheduleai.scheduleai.entity.AiRecommendation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface AiRecommendationRepository extends JpaRepository<AiRecommendation, Long> {
    List<AiRecommendation> findByDailyPlanIdOrderByCreatedAtDescIdDesc(Long planId);
    Optional<AiRecommendation> findByIdAndDailyPlanId(Long id, Long planId);
}
