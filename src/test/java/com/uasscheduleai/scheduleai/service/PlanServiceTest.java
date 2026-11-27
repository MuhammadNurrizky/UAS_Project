package com.uasscheduleai.scheduleai.service;

import com.uasscheduleai.scheduleai.dto.ApiDtos.*;
import com.uasscheduleai.scheduleai.entity.ScheduleItem.Priority;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import java.time.LocalTime;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

class PlanServiceTest {
    private ItemResponse item(long id, String start, String end) {
        return new ItemResponse(id, 1L, "Kegiatan", LocalTime.parse(start), LocalTime.parse(end),
                "Belajar", Priority.MEDIUM, null);
    }
    @Test
    void detectsNestedAndPartialOverlaps() {
        assertThat(PlanService.detectOverlaps(List.of(item(1, "08:00", "12:00"),
                item(2, "09:00", "10:00"), item(3, "11:00", "13:00")))).hasSize(2);
    }
    @Test
    void adjacentActivitiesDoNotOverlap() {
        assertThat(PlanService.detectOverlaps(List.of(item(1, "08:00", "09:00"),
                item(2, "09:00", "10:00")))).isEmpty();
    }
    @Test
    void rejectsReversedAndZeroLengthTimeRanges() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            assertThat(validator.validate(new ItemRequest("Belajar", LocalTime.NOON, LocalTime.of(11, 0),
                    "Belajar", Priority.HIGH, null))).isNotEmpty();
            assertThat(validator.validate(new ItemRequest("Belajar", LocalTime.NOON, LocalTime.NOON,
                    "Belajar", Priority.HIGH, null))).isNotEmpty();
            assertThat(validator.validate(new ItemRequest("Belajar", LocalTime.of(11, 0), LocalTime.NOON,
                    "Belajar", Priority.HIGH, null))).isEmpty();
        }
    }
}
