package com.uasscheduleai.scheduleai.planner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import java.time.DateTimeException;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/** Tool yang dapat dipanggil AI untuk membuat, mengubah, dan menghapus jadwal, hanya atas permintaan pengguna. */
@Component
public class ScheduleTools {
    private static final Logger log = LoggerFactory.getLogger(ScheduleTools.class);
    private final ScheduleRepository schedules;

    public ScheduleTools(ScheduleRepository schedules) {
        this.schedules = schedules;
    }

    @Tool(description = "Membuat jadwal/rencana baru di aplikasi. Panggil HANYA jika pengguna secara eksplisit meminta jadwal dibuat atau ditambahkan. Jangan panggil untuk sekadar memberi saran.")
    public String buatJadwal(
            @ToolParam(description = "Judul kegiatan, maksimal 150 karakter") String judul,
            @ToolParam(description = "Catatan, maksimal 255 karakter", required = false) String catatan,
            @ToolParam(description = "DAILY untuk setiap hari, WEEKLY untuk hari tertentu, atau ONCE untuk sekali saja") String pengulangan,
            @ToolParam(description = "Hari untuk WEEKLY, contoh [\"MONDAY\",\"WEDNESDAY\"]. Kosongkan untuk DAILY", required = false) List<String> hari,
            @ToolParam(description = "Waktu mulai, format yyyy-MM-ddTHH:mm (waktu lokal)") String waktuMulai,
            @ToolParam(description = "Waktu selesai, format yyyy-MM-ddTHH:mm, harus setelah waktu mulai") String waktuSelesai) {
        try {
            String title = judul == null ? "" : judul.trim();
            String notes = catatan == null ? "" : catatan.trim();
            if (title.isEmpty() || title.length() > 150) return "GAGAL: judul kosong atau terlalu panjang.";
            if (notes.length() > 255) return "GAGAL: catatan terlalu panjang.";

            Schedule.Recurrence recurrence = parseRecurrence(pengulangan);
            Set<DayOfWeek> days = parseDays(hari);
            if (recurrence == Schedule.Recurrence.WEEKLY && days.isEmpty()) {
                return "GAGAL: pengulangan WEEKLY memerlukan minimal satu hari.";
            }

            LocalDateTime start = LocalDateTime.parse(waktuMulai);
            LocalDateTime end = LocalDateTime.parse(waktuSelesai);
            if (!end.isAfter(start)) return "GAGAL: waktu selesai harus setelah waktu mulai.";

            Schedule schedule = new Schedule(title, notes, recurrence, days,
                    start.toLocalTime(), start.toLocalDate(), null);
            schedule.setEndDateTime(end);
            schedules.save(schedule);
            return "BERHASIL: jadwal \"" + title + "\" (id " + schedule.getId() + ") dibuat, mulai " + start + " sampai " + end + ", pengulangan " + recurrence + ".";
        } catch (DataAccessException ex) {
            log.error("Gagal menyimpan jadwal dari chatbot", ex);
            return "GAGAL: jadwal tidak dapat disimpan ke database. Beri tahu pengguna untuk memeriksa log aplikasi.";
        } catch (IllegalArgumentException | DateTimeException ex) {
            return "GAGAL: data jadwal tidak valid (periksa pengulangan, hari, dan format tanggal-waktu).";
        }
    }

    @Tool(description = "Mengubah jadwal yang sudah ada berdasarkan id. Panggil HANYA jika pengguna secara eksplisit meminta jadwal diubah. Isi semua field dengan nilai final; field yang tidak diubah tetap isi dengan nilai lama dari konteks.")
    public String ubahJadwal(
            @ToolParam(description = "ID jadwal yang akan diubah, dari konteks") Long id,
            @ToolParam(description = "Judul kegiatan final, maksimal 150 karakter") String judul,
            @ToolParam(description = "Catatan final, maksimal 255 karakter", required = false) String catatan,
            @ToolParam(description = "DAILY, WEEKLY, atau ONCE") String pengulangan,
            @ToolParam(description = "Hari untuk WEEKLY, contoh [\"MONDAY\"]. Kosongkan untuk DAILY", required = false) List<String> hari,
            @ToolParam(description = "Waktu mulai final, format yyyy-MM-ddTHH:mm") String waktuMulai,
            @ToolParam(description = "Waktu selesai final, format yyyy-MM-ddTHH:mm") String waktuSelesai) {
        try {
            if (id == null) return "GAGAL: id jadwal wajib diisi.";
            Optional<Schedule> found = schedules.findById(id);
            if (found.isEmpty()) return "GAGAL: jadwal dengan id " + id + " tidak ditemukan.";

            String title = judul == null ? "" : judul.trim();
            String notes = catatan == null ? "" : catatan.trim();
            if (title.isEmpty() || title.length() > 150) return "GAGAL: judul kosong atau terlalu panjang.";
            if (notes.length() > 255) return "GAGAL: catatan terlalu panjang.";

            Schedule.Recurrence recurrence = parseRecurrence(pengulangan);
            Set<DayOfWeek> days = parseDays(hari);
            if (recurrence == Schedule.Recurrence.WEEKLY && days.isEmpty()) {
                return "GAGAL: pengulangan WEEKLY memerlukan minimal satu hari.";
            }

            LocalDateTime start = LocalDateTime.parse(waktuMulai);
            LocalDateTime end = LocalDateTime.parse(waktuSelesai);
            if (!end.isAfter(start)) return "GAGAL: waktu selesai harus setelah waktu mulai.";

            Schedule schedule = found.get();
            schedule.update(title, notes, recurrence, days, start.toLocalTime(), start.toLocalDate(), null);
            schedule.setEndDateTime(end);
            schedules.save(schedule);
            return "BERHASIL: jadwal id " + id + " diubah menjadi \"" + title + "\", mulai " + start + " sampai " + end + ", pengulangan " + recurrence + ".";
        } catch (DataAccessException ex) {
            log.error("Gagal menyimpan jadwal dari chatbot", ex);
            return "GAGAL: jadwal tidak dapat disimpan ke database. Beri tahu pengguna untuk memeriksa log aplikasi.";
        } catch (IllegalArgumentException | DateTimeException ex) {
            return "GAGAL: data jadwal tidak valid (periksa pengulangan, hari, dan format tanggal-waktu).";
        }
    }

    @Tool(description = "Menghapus jadwal berdasarkan id. Panggil HANYA jika pengguna secara eksplisit meminta jadwal dihapus. Jika tidak yakin id-nya, tanyakan ulang kepada pengguna.")
    public String hapusJadwal(@ToolParam(description = "ID jadwal yang akan dihapus, dari konteks") Long id) {
        if (id == null) return "GAGAL: id jadwal wajib diisi.";
        if (!schedules.existsById(id)) return "GAGAL: jadwal dengan id " + id + " tidak ditemukan.";
        schedules.deleteById(id);
        return "BERHASIL: jadwal id " + id + " dihapus.";
    }

    private static Schedule.Recurrence parseRecurrence(String value) {
        return Schedule.Recurrence.valueOf(value == null ? "" : value.trim().toUpperCase(Locale.ROOT));
    }

    private static Set<DayOfWeek> parseDays(List<String> hari) {
        Set<DayOfWeek> days = new LinkedHashSet<>();
        if (hari != null) {
            for (String h : hari) days.add(DayOfWeek.valueOf(h.trim().toUpperCase(Locale.ROOT)));
        }
        return days;
    }
}
