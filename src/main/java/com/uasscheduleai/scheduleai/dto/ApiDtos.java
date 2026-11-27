package com.uasscheduleai.scheduleai.dto;

import com.uasscheduleai.scheduleai.entity.*;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.List;

public final class ApiDtos {
    private ApiDtos() {}
    public record PlanRequest(@NotNull LocalDate date, @NotBlank @Size(max = 200) String title,
                              @Size(max = 5000) String notes) {}
    public record ItemRequest(@NotBlank @Size(max = 200) String title,
                              @NotNull LocalTime startTime, @NotNull LocalTime endTime,
                              @NotBlank @Size(max = 100) String category,
                              @NotNull ScheduleItem.Priority priority, @Size(max = 5000) String notes) {
        @AssertTrue(message = "endTime harus lebih akhir daripada startTime (dalam hari yang sama)")
        public boolean isTimeRangeValid() {
            return startTime == null || endTime == null || endTime.isAfter(startTime);
        }
    }
    public record RecommendationRequest(@Size(max = 2000) String focus) {}
    public record OverlapWarning(Long firstItemId, Long secondItemId, String message) {}
    public record ItemResponse(Long id, Long planId, String title, LocalTime startTime,
                               LocalTime endTime, String category, ScheduleItem.Priority priority, String notes) {
        public static ItemResponse from(ScheduleItem i) {
            return new ItemResponse(i.getId(), i.getDailyPlan().getId(), i.getTitle(), i.getStartTime(),
                    i.getEndTime(), i.getCategory(), i.getPriority(), i.getNotes());
        }
    }
    public record PlanResponse(Long id, LocalDate date, String title, String notes, Instant createdAt,
                               List<ItemResponse> items, List<OverlapWarning> warnings) {}
    public record ItemMutationResponse(ItemResponse item, List<OverlapWarning> warnings) {}
    public record ApplyRecommendationResponse(List<ItemResponse> items, List<OverlapWarning> warnings) {}
    public record RecommendationResponse(Long id, Long planId, String focus, String content,
                                         String model, Instant createdAt) {
        public static RecommendationResponse from(AiRecommendation r) {
            return new RecommendationResponse(r.getId(), r.getDailyPlan().getId(), r.getFocus(),
                    r.getContent(), r.getModel(), r.getCreatedAt());
        }
    }
    public record PingResponse(String model, String message) {}
}
