package com.uasscheduleai.scheduleai.planner;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface TodoRepository extends JpaRepository<Todo,Long>{ List<Todo> findByCompletedFalseOrderByDeadlineAsc(); }
