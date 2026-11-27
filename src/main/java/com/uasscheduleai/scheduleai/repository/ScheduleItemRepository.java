package com.uasscheduleai.scheduleai.repository;

import com.uasscheduleai.scheduleai.entity.ScheduleItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface ScheduleItemRepository extends JpaRepository<ScheduleItem, Long> {
    List<ScheduleItem> findByDailyPlanIdOrderByStartTimeAscIdAsc(Long planId);
    Optional<ScheduleItem> findByIdAndDailyPlanId(Long id, Long planId);
}
