package com.uasscheduleai.scheduleai.service;

import com.uasscheduleai.scheduleai.dto.ApiDtos.*;
import com.uasscheduleai.scheduleai.entity.*;
import com.uasscheduleai.scheduleai.exception.NotFoundException;
import com.uasscheduleai.scheduleai.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class PlanService {
    private final DailyPlanRepository plans;
    private final ScheduleItemRepository items;
    public PlanService(DailyPlanRepository plans, ScheduleItemRepository items) {
        this.plans = plans; this.items = items;
    }
    public List<PlanResponse> list(LocalDate date) {
        return (date == null ? plans.findAllByOrderByDateAsc() : plans.findByDateOrderByIdAsc(date))
                .stream().map(this::response).toList();
    }
    public PlanResponse get(Long id) { return response(requirePlan(id)); }
    @Transactional
    public PlanResponse create(PlanRequest request) {
        return response(plans.saveAndFlush(new DailyPlan(request.date(), request.title(), request.notes())));
    }
    @Transactional
    public PlanResponse update(Long id, PlanRequest request) {
        DailyPlan plan = requirePlan(id);
        plan.update(request.date(), request.title(), request.notes());
        plans.flush();
        return response(plan);
    }
    @Transactional
    public void delete(Long id) { plans.delete(requirePlan(id)); }
    public List<ItemResponse> listItems(Long planId) {
        requirePlan(planId);
        return items.findByDailyPlanIdOrderByStartTimeAscIdAsc(planId).stream().map(ItemResponse::from).toList();
    }
    public ItemResponse getItem(Long planId, Long itemId) { return ItemResponse.from(requireItem(planId, itemId)); }
    @Transactional
    public ItemMutationResponse createItem(Long planId, ItemRequest request) {
        validateTime(request);
        ScheduleItem item = new ScheduleItem(requirePlan(planId));
        apply(item, request);
        items.saveAndFlush(item);
        return new ItemMutationResponse(ItemResponse.from(item), warningsForPlan(planId));
    }
    @Transactional
    public ItemMutationResponse updateItem(Long planId, Long itemId, ItemRequest request) {
        validateTime(request);
        ScheduleItem item = requireItem(planId, itemId);
        apply(item, request);
        items.flush();
        return new ItemMutationResponse(ItemResponse.from(item), warningsForPlan(planId));
    }
    @Transactional
    public void deleteItem(Long planId, Long itemId) { items.delete(requireItem(planId, itemId)); }
    public DailyPlan requirePlan(Long id) {
        return plans.findById(id).orElseThrow(() -> new NotFoundException("Rencana harian tidak ditemukan."));
    }
    private ScheduleItem requireItem(Long planId, Long itemId) {
        return items.findByIdAndDailyPlanId(itemId, planId)
                .orElseThrow(() -> new NotFoundException("Kegiatan tidak ditemukan pada rencana ini."));
    }
    private void validateTime(ItemRequest r) {
        if (r.startTime() == null || r.endTime() == null || !r.endTime().isAfter(r.startTime())) {
            throw new IllegalArgumentException("Rentang waktu tidak valid.");
        }
    }
    private void apply(ScheduleItem item, ItemRequest r) {
        item.update(r.title(), r.startTime(), r.endTime(), r.category(), r.priority(), r.notes());
    }
    private PlanResponse response(DailyPlan plan) {
        List<ItemResponse> entries = items.findByDailyPlanIdOrderByStartTimeAscIdAsc(plan.getId())
                .stream().map(ItemResponse::from).toList();
        return new PlanResponse(plan.getId(), plan.getDate(), plan.getTitle(), plan.getNotes(),
                plan.getCreatedAt(), entries, detectOverlaps(entries));
    }
    private List<OverlapWarning> warningsForPlan(Long planId) {
        return detectOverlaps(items.findByDailyPlanIdOrderByStartTimeAscIdAsc(planId)
                .stream().map(ItemResponse::from).toList());
    }
    public static List<OverlapWarning> detectOverlaps(List<ItemResponse> entries) {
        List<OverlapWarning> warnings = new ArrayList<>();
        for (int i = 0; i < entries.size(); i++) {
            for (int j = i + 1; j < entries.size(); j++) {
                ItemResponse a = entries.get(i), b = entries.get(j);
                if (a.startTime().isBefore(b.endTime()) && b.startTime().isBefore(a.endTime())) {
                    warnings.add(new OverlapWarning(a.id(), b.id(), "Waktu kegiatan saling bertumpang tindih."));
                }
            }
        }
        return List.copyOf(warnings);
    }
}
