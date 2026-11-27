package com.uasscheduleai.scheduleai.controller;

import com.uasscheduleai.scheduleai.dto.ApiDtos.*;
import com.uasscheduleai.scheduleai.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class AiController {
    private final AiService ai;
    private final RecommendationHistoryService history;
    private final RecommendationApplyService apply;
    public AiController(AiService ai, RecommendationHistoryService history, RecommendationApplyService apply) {
        this.ai = ai; this.history = history; this.apply = apply;
    }
    @GetMapping("/api/ai/ping")
    public PingResponse ping() { return ai.ping(); }
    @PostMapping("/api/plans/{id}/ai-recommendations") @ResponseStatus(HttpStatus.CREATED)
    public RecommendationResponse generate(@PathVariable Long id,
            @Valid @RequestBody(required = false) RecommendationRequest request) {
        return ai.generate(id, request);
    }
    @GetMapping("/api/plans/{id}/ai-recommendations")
    public List<RecommendationResponse> list(@PathVariable Long id) { return history.list(id); }
    @PostMapping("/api/plans/{id}/ai-recommendations/{recId}/apply")
    public ApplyRecommendationResponse applyRecommendation(@PathVariable Long id, @PathVariable Long recId) {
        return apply.apply(id, recId);
    }
}
