package com.uasscheduleai.scheduleai.controller;

import com.uasscheduleai.scheduleai.dto.ApiDtos.*;
import com.uasscheduleai.scheduleai.service.PlanService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/plans")
public class PlanController {
    private final PlanService service;
    public PlanController(PlanService service) { this.service = service; }
    @GetMapping
    public List<PlanResponse> list(@RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) { return service.list(date); }
    @GetMapping("/{id}")
    public PlanResponse get(@PathVariable Long id) { return service.get(id); }
    @PostMapping
    public ResponseEntity<PlanResponse> create(@Valid @RequestBody PlanRequest request) {
        PlanResponse result = service.create(request);
        return ResponseEntity.created(URI.create("/api/plans/" + result.id())).body(result);
    }
    @PutMapping("/{id}")
    public PlanResponse update(@PathVariable Long id, @Valid @RequestBody PlanRequest request) {
        return service.update(id, request);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}
