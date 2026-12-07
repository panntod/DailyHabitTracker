package com.dailyhabit.model;

import com.dailyhabit.util.ValidationUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TreeSet;

/**
 * Represents a frequency habit: a habit that runs on a schedule of one or more
 * times of day (e.g. 07:30, 12:00, 15:15).
 * Inherits from DailyHabit, so completion tracking and progress calculation stay
 * identical to a daily habit; it only adds the list of schedule times.
 */
public class FrequencyHabit extends DailyHabit {
    private final List<String> jadwalWaktu = new ArrayList<>();

    public FrequencyHabit() {
        super();
    }

    public FrequencyHabit(int idHabit, int userId, String namaHabit, String deskripsi,
                          Category category, int target, LocalDateTime createdAt, boolean active) {
        super(idHabit, userId, namaHabit, deskripsi, category, target, createdAt, active);
    }

    public FrequencyHabit(int userId, String namaHabit, String deskripsi, Category category, int target) {
        super(userId, namaHabit, deskripsi, category, target);
    }

    @Override
    public String getHabitType() {
        return "FREQUENCY";
    }

    /** Daftar waktu pelaksanaan (format "HH:mm", terurut naik, tanpa duplikat). */
    public List<String> getJadwalWaktu() {
        return Collections.unmodifiableList(jadwalWaktu);
    }

    /** Mengganti seluruh jadwal. Setiap waktu divalidasi, dinormalisasi, diurutkan, dan duplikat dibuang. */
    public void setJadwalWaktu(List<String> waktu) {
        TreeSet<String> sorted = new TreeSet<>();
        if (waktu != null) {
            for (String w : waktu) {
                sorted.add(ValidationUtils.normalizeTime(w));
            }
        }
        jadwalWaktu.clear();
        jadwalWaktu.addAll(sorted);
        setTarget(Math.max(1, jadwalWaktu.size()));   // target otomatis = jumlah waktu pada jadwal
    }

    /** Bentuk teks untuk disimpan di database, contoh: "07:30,12:00,15:15". */
    public String getJadwalAsString() {
        return String.join(",", jadwalWaktu);
    }

    /** Membaca teks dari database; entri yang tidak valid dilewati agar data lama tidak merusak aplikasi. */
    public void setJadwalFromString(String stored) {
        List<String> valid = new ArrayList<>();
        if (stored != null) {
            for (String token : stored.split(",")) {
                if (ValidationUtils.isValidTime(token)) {
                    valid.add(token);
                }
            }
        }
        setJadwalWaktu(valid);
    }
}