package com.uasscheduleai.scheduleai.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.uasscheduleai.scheduleai.dto.ApiDtos.*;
import com.uasscheduleai.scheduleai.exception.AiUnavailableException;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AiService {
    private final ChatClient chat;
    private final PlanService plans;
    private final RecommendationHistoryService history;
    private final ObjectMapper mapper;
    private final String model;
    public AiService(ChatClient chat, PlanService plans, RecommendationHistoryService history,
                     ObjectMapper mapper, @Value("${spring.ai.openai.chat.options.model}") String model) {
        this.chat = chat; this.plans = plans; this.history = history; this.mapper = mapper; this.model = model;
    }
    public PingResponse ping() {
        return new PingResponse(model, call("Balas singkat: koneksi AI berhasil."));
    }
    public RecommendationResponse generate(Long planId, RecommendationRequest request) {
        PlanResponse plan = plans.get(planId);
        String focus = request == null ? null : request.focus();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("plan", plan);
        data.put("focus", focus);
        String json;
        try {
            json = mapper.writeValueAsString(data);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Gagal menyusun data jadwal.");
        }
        // Network calls intentionally run outside any database transaction.
        String content = call("Analisis data JSON berikut. Berikan ringkasan, peringatan bentrok, "
                + "dan usulan jadwal berjam yang mempertimbangkan prioritas dan istirahat. "
                + "Jangan menambahkan klaim tentang kegiatan yang tidak ada. DATA:\n" + json);
        return history.save(planId, focus, content, model);
    }
    private String call(String prompt) {
        try {
            String result = chat.prompt().user(prompt).call().content();
            if (result == null || result.isBlank()) throw new AiUnavailableException();
            return result;
        } catch (RuntimeException ex) {
            // Never return/log the provider exception: it can contain headers or response bodies.
            throw new AiUnavailableException();
        }
    }
}
