# Daily Habit Tracker

Aplikasi desktop (Java Swing + PostgreSQL) untuk mencatat habit harian dan mingguan.

## Alur kerja

```
View (layar)  ->  Controller (aturan & logika)  ->  Repository (SQL)  ->  PostgreSQL
```

Satu fitur hanya melewati tiga langkah itu. Tidak ada lapisan perantara lain.

## Struktur folder (`src/main/java/com/dailyhabit`)

| Folder | Isi | Tugasnya |
|---|---|---|
| `view/` | LoginFrame, RegisterFrame, DashboardFrame, dan panel-panelnya | Tampilan saja, tidak ada SQL |
| `controller/` | `AuthController`, `HabitController`, `ProgressController` | Aturan bisnis; dipanggil oleh view |
| `repository/` | `UserRepository`, `HabitRepository`, `HabitLogRepository`, `CategoryRepository` | Satu kelas per tabel, isinya hanya SQL |
| `model/` | `User`, `Category`, `Habit` (+ `DailyHabit`, `WeeklyHabit`), `HabitLog` | Data |
| `config/` | `Database` | Koneksi ke PostgreSQL |
| `util/` | `DateUtils`, `ValidationUtils`, `StreakCalculator` | Fungsi bantu |

## Siapa mengerjakan apa

- **AuthController**: daftar, login, logout, menyimpan user yang sedang login.
- **HabitController**: tambah / ubah / hapus / cari habit, daftar habit hari ini, selesaikan dan batalkan (undo).
- **ProgressController**: angka Dashboard, Statistik (total, minggu ini, bulan ini, streak), dan Riwayat.

## Konfigurasi database

Nilai dibaca dari environment variable (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`),
lalu `src/main/resources/application.properties`, lalu default. Buat tabelnya dengan:
`psql -d daily_habit_tracker -f database/schema.sql`

## Status

Sudah jalan: model (termasuk perhitungan progres Daily vs Weekly), `Database`, `DateUtils`,
`ValidationUtils`, `StreakCalculator`, dan angka di `ProgressController` yang tidak butuh SQL.
Masih `TODO` (melempar `UnsupportedOperationException`): isi SQL semua repository dan
method controller yang menandainya. Di setiap TODO sudah ada langkah-langkahnya.
