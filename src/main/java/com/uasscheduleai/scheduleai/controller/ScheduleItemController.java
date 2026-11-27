package com.uasscheduleai.scheduleai.controller;

import com.uasscheduleai.scheduleai.dto.ApiDtos.*;
import com.uasscheduleai.scheduleai.service.PlanService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/plans/{planId}/items")
public class ScheduleItemController {
    private final PlanService service;
    public ScheduleItemController(PlanService service) { this.service = service; }
    @GetMapping
    public List<ItemResponse> list(@PathVariable Long planId) { return service.listItems(planId); }
    @GetMapping("/{itemId}")
    public ItemResponse get(@PathVariable Long planId, @PathVariable Long itemId) {
        return service.getItem(planId, itemId);
    }
    @PostMapping
    public ResponseEntity<ItemMutationResponse> create(@PathVariable Long planId,
                                                       @Valid @RequestBody ItemRequest request) {
        ItemMutationResponse result = service.createItem(planId, request);
        return ResponseEntity.created(URI.create("/api/plans/" + planId + "/items/" + result.item().id())).body(result);
    }
    @PutMapping("/{itemId}")
    public ItemMutationResponse update(@PathVariable Long planId, @PathVariable Long itemId,
                                       @Valid @RequestBody ItemRequest request) {
        return service.updateItem(planId, itemId, request);
    }
    @DeleteMapping("/{itemId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long planId, @PathVariable Long itemId) {
        service.deleteItem(planId, itemId);
    }
}
