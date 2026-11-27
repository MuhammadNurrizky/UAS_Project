package com.uasscheduleai.scheduleai.repository;

import com.uasscheduleai.scheduleai.entity.DailyPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface DailyPlanRepository extends JpaRepository<DailyPlan, Long> {
    List<DailyPlan> findAllByOrderByDateAsc();
    List<DailyPlan> findByDateOrderByIdAsc(LocalDate date);
}
