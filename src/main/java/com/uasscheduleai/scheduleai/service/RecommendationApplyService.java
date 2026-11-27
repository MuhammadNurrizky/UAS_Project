package com.uasscheduleai.scheduleai.service;

import com.uasscheduleai.scheduleai.dto.ApiDtos.*;
import com.uasscheduleai.scheduleai.entity.*;
import com.uasscheduleai.scheduleai.exception.NotFoundException;
import com.uasscheduleai.scheduleai.exception.UnprocessableRecommendationException;
import com.uasscheduleai.scheduleai.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Menerapkan usulan jadwal dari saran AI menjadi kegiatan baru.
 * Seluruh proses berjalan dalam satu transaksi: jika validasi gagal atau ada bentrok,
 * tidak ada kegiatan yang disimpan dan data yang sudah ada tetap utuh.
 */
@Service
public class RecommendationApplyService {
    private static final int MAX_TITLE = 200;
    private static final int MAX_BLOCKS = 20;
    private static final String DEFAULT_CATEGORY = "Saran AI";
    private static final Pattern BLOCK = Pattern.compile(
            "^\\s*(?:[-*\\u2022]|\\d+[.)])?\\s*\\**\\s*(\\d{1,2})[:.](\\d{2})\\s*"
            + "(?:-|\\u2013|\\u2014|sampai|s/d)\\s*(\\d{1,2})[:.](\\d{2})\\**\\s*"
            + "[:\\-\\u2013\\u2014|]?\\s*(.*?)\\s*$",
            Pattern.CASE_INSENSITIVE);

    private final PlanService plans;
    private final ScheduleItemRepository items;
    private final AiRecommendationRepository recommendations;

    public RecommendationApplyService(PlanService plans, ScheduleItemRepository items,
                                      AiRecommendationRepository recommendations) {
        this.plans = plans; this.items = items; this.recommendations = recommendations;
    }

    @Transactional
    public ApplyRecommendationResponse apply(Long planId, Long recId) {
        DailyPlan plan = plans.requirePlan(planId);
        AiRecommendation rec = recommendations.findByIdAndDailyPlanId(recId, planId)
                .orElseThrow(() -> new NotFoundException("Saran AI tidak ditemukan pada rencana ini."));

        List<Block> blocks = parse(rec.getContent());
        if (blocks.isEmpty()) {
            throw new UnprocessableRecommendationException(
                    "Saran ini tidak memuat usulan jadwal yang bisa diterapkan. Format yang didukung: \"08:00 - 09:30 Judul kegiatan\".");
        }
        if (blocks.size() > MAX_BLOCKS) {
            throw new UnprocessableRecommendationException("Saran memuat terlalu banyak usulan (maksimal " + MAX_BLOCKS + "). Tidak ada perubahan yang diterapkan.");
        }

        blocks.sort(Comparator.comparing(Block::start).thenComparing(Block::end));
        for (int i = 1; i < blocks.size(); i++) {
            Block prev = blocks.get(i - 1), cur = blocks.get(i);
            if (cur.start().isBefore(prev.end())) {
                throw new UnprocessableRecommendationException("Usulan dalam saran saling bertabrakan (\"" + prev.title()
                        + "\" dan \"" + cur.title() + "\"). Tidak ada perubahan yang diterapkan.");
            }
        }

        List<ScheduleItem> existing = items.findByDailyPlanIdOrderByStartTimeAscIdAsc(planId);
        for (Block b : blocks) {
            for (ScheduleItem e : existing) {
                if (b.start().isBefore(e.getEndTime()) && e.getStartTime().isBefore(b.end())) {
                    throw new UnprocessableRecommendationException("Usulan \"" + b.title() + "\" (" + b.start() + " - " + b.end()
                            + ") bertabrakan dengan kegiatan \"" + e.getTitle() + "\". Tidak ada perubahan yang diterapkan.");
                }
            }
        }

        List<ItemResponse> created = new ArrayList<>();
        for (Block b : blocks) {
            ScheduleItem item = new ScheduleItem(plan);
            item.update(b.title(), b.start(), b.end(), DEFAULT_CATEGORY, ScheduleItem.Priority.MEDIUM,
                    "Diterapkan dari saran AI #" + recId);
            created.add(ItemResponse.from(items.saveAndFlush(item)));
        }

        List<OverlapWarning> warnings = PlanService.detectOverlaps(
                items.findByDailyPlanIdOrderByStartTimeAscIdAsc(planId).stream().map(ItemResponse::from).toList());
        return new ApplyRecommendationResponse(created, warnings);
    }

    static List<Block> parse(String content) {
        List<Block> blocks = new ArrayList<>();
        if (content == null) return blocks;
        for (String line : content.split("\\R")) {
            Matcher m = BLOCK.matcher(line);
            if (!m.matches()) continue;
            LocalTime start = time(m.group(1), m.group(2));
            LocalTime end = time(m.group(3), m.group(4));
            String title = m.group(5).replace("*", "").replaceAll("^[\\s:|\\-\\u2013\\u2014]+", "").trim();
            if (start == null || end == null || !end.isAfter(start) || title.isEmpty()) continue;
            if (title.length() > MAX_TITLE) title = title.substring(0, MAX_TITLE);
            blocks.add(new Block(start, end, title));
        }
        return blocks;
    }

    private static LocalTime time(String hour, String minute) {
        int h = Integer.parseInt(hour), m = Integer.parseInt(minute);
        return (h < 24 && m < 60) ? LocalTime.of(h, m) : null;
    }

    private record Block(LocalTime start, LocalTime end, String title) {}
}
