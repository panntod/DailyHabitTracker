# 🌟 Daily Habit Tracker
**Full-Stack Modern Java Desktop Application with MVC Architecture & PostgreSQL**

---

## 1. Deskripsi Aplikasi

**Daily Habit Tracker** adalah aplikasi desktop berbasis **Java Swing** yang dirancang untuk membantu pengguna membangun, memantau, dan mempertahankan kebiasaan positif sehari-hari. Aplikasi ini menerapkan pola arsitektur **Model-View-Controller (MVC)** dengan pemisahan tanggung jawab yang ketat antara antarmuka pengguna (Frontend), logika bisnis & pemrosesan data (Backend), serta basis data relasional (**PostgreSQL**).

Aplikasi ini mengusung antarmuka pengguna modern bernuansa *productivity dashboard* modern (sidebar gelap, kartu gradasi, tabel dengan badge) dengan komponen grafis kustom yang elegan, responsif, dan bebas dari tampilan kaku khas Java Swing default.

---

## 2. Tujuan Aplikasi

1. **Manajemen Kebiasaan**: Membantu pengguna mencatat kebiasaan harian (*Daily*) maupun mingguan (*Weekly*) dengan target terukur.
2. **Monitoring Konsistensi**: Memberikan umpan balik visual instan mengenai progres harian, streak konsistensi, dan tingkat kepatuhan.
3. **Analisis Produktivitas**: Menyajikan statistik komprehensif (mingguan, bulanan, habit terfavorit) untuk evaluasi performa diri.
4. **Penerapan OOP Tingkat Lanjut**: Mengimplementasikan prinsip-prinsip Object-Oriented Programming (OOP) secara nyata, mencakup *Abstraction*, *Inheritance*, *Polymorphism*, dan *Encapsulation*.

---

## 3. Fitur Utama

### A. Autentikasi & Keamanan (Authentication)
- **Registrasi Akun Baru**: Validasi panjang karakter, format, dan keunikan username.
- **Login Terenkripsi**: Verifikasi identitas dengan **BCrypt** hashing (salt round 12), tanpa penyimpanan password plaintext.
- **Multi-User Isolation**: Setiap pengguna hanya dapat melihat, mengelola, dan melacak kebiasaan milik sendiri (`user_id`).
- **Logout Session**: Menutup sesi aktif dan kembali ke layar login dengan aman.

### B. Dashboard Interaktif
- **Greeting Personal**: Menyapa nama pengguna beserta tanggal hari ini secara dinamis.
- **Kartu Metrik Cepat**:
  - Total Habit Aktif
  - Habit Selesai Hari Ini
  - Habit Belum Selesai
  - Persentase Progres Harian (dengan progress bar kustom)
- **Daftar Habit Hari Ini**: Tombol penyelesaian (*Complete*) dan pembatalan (*Undo*) instan.
- **Widget Ringkasan Aktivitas**: Menampilkan *current streak* dan rekor streak terpanjang.

### C. Kelola Habit (CRUD Lengkap)
- **Tambah Habit Baru**: Modal dialog input nama, deskripsi, kategori, tipe (*Daily* / *Weekly*), dan target frekuensi.
- **Edit Habit**: Memperbarui nama, deskripsi, kategori, atau target habit yang sudah ada.
- **Hapus Habit**: Penghapusan data habit beserta seluruh log riwayat terkait dengan dialog konfirmasi konfirmasi ganda.
- **Pencarian Real-Time**: Pencarian habit berdasarkan nama atau kategori dengan penyaringan instan.

### D. Tracking Habit Harian (Daily Habit)
- Menampilkan seluruh habit yang perlu diselesaikan.
- Tombol **Selesaikan** / **✓ Selesai (Undo)** interaktif.
- **Pencegahan Penyelesaian Ganda**: Menjamin satu habit hanya dapat diselesaikan satu kali per tanggal.
- Pembaruan progres visual otomatis tanpa me-reload aplikasi secara manual.

### E. Riwayat Aktivitas (History)
- Menampilkan rekam jejak penyelesaian habit dalam bentuk tabel bergaya modern.
- Menampilkan kolom: No, Nama Habit, Kategori, Tipe, Tanggal Selesai, dan Status.
- **Filter Fleksibel**: Penyaringan berdasarkan kategori tertentu serta rentang tanggal (*Start Date* & *End Date*).
- Tombol Reset untuk mengembalikan filter ke kondisi awal.

### F. Statistik & Performa (Statistics)
- **Total Penyelesaian**: Total seluruh aktivitas habit yang berhasil diselesaikan sepanjang waktu.
- **Progres Hari Ini**: Persentase kepatuhan target harian.
- **Statistik Mingguan**: Jumlah habit yang diselesaikan dalam rentang Senin hingga Minggu berjalan.
- **Statistik Bulanan**: Akumulasi penyelesaian pada bulan aktif.
- **Habit Paling Konsisten**: Habit dengan frekuensi penyelesaian terbanyak.
- **Streak Tracker**: Perhitungan otomatis hari berturut-turut (*Current Streak*) dan rekor terpanjang (*Longest Streak*).

---

## 4. Teknologi yang Digunakan

| Komponen | Teknologi | Keterangan |
| :--- | :--- | :--- |
| **Bahasa Pemrograman** | Java 17+ (JDK 21) | Sintaks modern, OOP murni, dan strongly-typed |
| **GUI Framework** | Java Swing | Native desktop interface dengan tata letak klasik |
| **Look and Feel** | Swing kustom (Theme) | Sidebar gelap, kartu gradasi, tabel dengan badge status; Look and Feel sistem tidak dipakai |
| **Build Tool** | Apache Maven | Manajemen dependency dan build lifecycle |
| **Database** | PostgreSQL | Relational database ACID-compliant |
| **Database Driver** | PostgreSQL JDBC Driver | Eksekusi query dengan `PreparedStatement` aman |
| **Keamanan Password** | jBCrypt (0.4) | Algoritma hashing adaptif blowfish dengan salt |
| **Testing** | JUnit Jupiter 5 | Automated integration testing end-to-end |

---

## 5. Arsitektur MVC (Model-View-Controller)

Aplikasi dibangun dengan arsitektur **MVC murni**:

```
                 [ USER INTERACTION ]
                          │
                          ▼
                    ┌───────────┐
                    │   VIEW    │ (Java Swing UI Components)
                    └─────┬─────┘
                          │ Memanggil Controller
                          ▼
                    ┌───────────┐
                    │CONTROLLER │ (LoginController, HabitController, ProgressController)
                    └─────┬─────┘
                          │ Menjalankan Business Logic
                          ▼
                    ┌───────────┐
                    │  SERVICE  │ (AuthService, HabitService, ProgressService, StatisticsService)
                    └─────┬─────┘
                          │ Akses Data
                          ▼
                    ┌───────────┐
                    │REPOSITORY │ (UserRepository, HabitRepository, HabitLogRepository)
                    └─────┬─────┘
                          │ SQL Query via PreparedStatement
                          ▼
                    ┌───────────┐
                    │ DATABASE  │ (PostgreSQL: daily_habit_tracker)
                    └───────────┘
```

- **Frontend (View)**: Bertanggung jawab murni atas visualisasi UI, animasi hover, layout, dan interaksi pengguna. Frontend **sama sekali tidak** memanggil SQL query langsung.
- **Controller**: Mengorkestrasi aliran data antara View dan Service, menjalankan `SwingWorker` atau background thread agar UI tidak mengalami freeze (*thread safety*).
- **Service**: Mengelola aturan bisnis (*business rules*), validasi data, kalkulasi streak/progres, dan manipulasi objek OOP.
- **Repository**: Melakukan operasi I/O basis data menggunakan `PreparedStatement`, mengelola transaksi, dan memetakan `ResultSet` ke objek Model.
- **Model**: Entitas representasi data dan hirarki objek OOP berorientasi objek.

---

## 6. Struktur Folder Project

```
DailyHabitTracker/
├── pom.xml                                 # Konfigurasi dependensi Maven & build plugin
├── README.md                               # Dokumentasi lengkap sistem
├── .gitignore                              # Aturan ignore file build/IDE
│
├── database/
│   └── schema.sql                          # Skrip DDL & DML skema database PostgreSQL
│
├── screenshots/                            # Folder hasil tangkapan layar UI aplikasi
│   ├── 01_login_screen.png
│   ├── 02_register_screen.png
│   └── 03_dashboard_screen.png
│
└── src/
    ├── main/
    │   ├── java/com/dailyhabit/
    │   │   ├── Main.java                   # Entry point aplikasi utama
    │   │   │
    │   │   ├── config/
    │   │   │   └── DatabaseConnection.java # Singleton koneksi PostgreSQL & failover config
    │   │   │
    │   │   ├── model/
    │   │   │   ├── Habit.java              # Abstract parent class habit
    │   │   │   ├── DailyHabit.java         # Subclass habit harian (Inheritance)
    │   │   │   ├── WeeklyHabit.java        # Subclass habit mingguan (Inheritance)
    │   │   │   ├── User.java               # Model data pengguna
    │   │   │   ├── Category.java           # Model data kategori
    │   │   │   └── HabitLog.java           # Model log riwayat penyelesaian habit
    │   │   │
    │   │   ├── repository/
    │   │   │   ├── UserRepository.java     # Akses data users
    │   │   │   ├── HabitRepository.java    # Akses data habits
    │   │   │   ├── HabitLogRepository.java # Akses data habit_logs
    │   │   │   └── CategoryRepository.java # Akses data categories
    │   │   │
    │   │   ├── service/
    │   │   │   ├── AuthService.java        # Layanan autentikasi & BCrypt
    │   │   │   ├── HabitService.java       # Layanan aturan CRUD & completion
    │   │   │   ├── ProgressService.java    # Layanan kalkulasi progres polimorfis
    │   │   │   └── StatisticsService.java  # Layanan kalkulasi statistik & streak
    │   │   │
    │   │   ├── controller/
    │   │   │   ├── LoginController.java    # Kontroler sesi & login
    │   │   │   ├── HabitController.java    # Kontroler CRUD & tracking habit
    │   │   │   └── ProgressController.java # Kontroler dashboard & statistik
    │   │   │
    │   │   ├── view/
    │   │   │   ├── LoginFrame.java         # Form antarmuka login
    │   │   │   ├── RegisterFrame.java      # Form antarmuka registrasi
    │   │   │   ├── DashboardFrame.java     # Frame utama dengan navigasi CardLayout
    │   │   │   ├── DailyHabitPanel.java    # Panel pelacak habit hari ini
    │   │   │   ├── ManageHabitPanel.java   # Panel CRUD manajemen habit
    │   │   │   ├── HistoryPanel.java       # Panel riwayat penyelesaian & filter
    │   │   │   ├── StatisticsPanel.java    # Panel ringkasan metrik statistik
    │   │   │   └── components/
    │   │   │       ├── Sidebar.java        # Komponen navigasi menu samping
    │   │   │       ├── HeaderPanel.java    # Komponen header dinamis & sapaan
    │   │   │       ├── HabitCard.java      # Komponen kartu habit kustom
    │   │   │       ├── ProgressCard.java   # Komponen kartu statistik metrik
    │   │   │       └── CustomButton.java   # Komponen tombol modern dengan animasi
    │   │   │
    │   │   └── util/
    │   │       ├── DateUtils.java          # Utilitas format tanggal & kalkulasi periode
    │   │       └── ValidationUtils.java    # Utilitas validasi input pengguna
    │   │
    │   └── resources/
    │       └── application.properties      # Konfigurasi koneksi PostgreSQL default
    │
    └── test/
        └── java/com/dailyhabit/
            ├── DailyHabitIntegrationTest.java # Suite uji integrasi lengkap
            └── ScreenshotGeneratorTest.java   # Generator visual snapshot otomatis
```

> **Catatan Struktur Package:**
> Kelas abstract `Habit.java` ditempatkan langsung di package `com.dailyhabit.model` karena kata `abstract` merupakan kata kunci khusus (*reserved keyword*) dalam spesifikasi bahasa Java (JLS §3.9), sehingga tidak dapat dijadikan nama package pengidentifikasi kode Java murni (`com.dailyhabit.model.abstract` bersifat *illegal identifier*).

---

## 7. Entity dan Relasi Database

### Skema Relasional (ERD)

```
┌──────────────────────┐         1:N         ┌────────────────────────┐
│        users         ├────────────────────<│         habits         │
├──────────────────────┤                     ├────────────────────────┤
│ PK  id               │                     │ PK  id                 │
│     name             │                     │ FK  user_id            │
│     username (UQ)    │                     │ FK  category_id        │
│     password_hash    │                     │     name               │
│     created_at       │                     │     description        │
└──────────────────────┘                     │     habit_type         │
                                             │     target             │
┌──────────────────────┐         1:N         │     is_active          │
│      categories      ├────────────────────<│     created_at         │
├──────────────────────┤                     └───────────┬────────────┘
│ PK  id               │                                 │ 1
│     name (UQ)        │                                 │
└──────────────────────┘                                 │ 1:N
                                                         ▼
                                             ┌────────────────────────┐
                                             │       habit_logs       │
                                             ├────────────────────────┤
                                             │ PK  id                 │
                                             │ FK  habit_id           │
                                             │     completion_date    │
                                             │     status             │
                                             │     created_at         │
                                             └────────────────────────┘
```

### Definisi Tabel
1. **`users`**: Menyimpan identitas pengguna, username unik, dan hash password BCrypt.
2. **`categories`**: Menyimpan data kategori bawaan (*Academic*, *Health*, *Personal*, *Productivity*).
3. **`habits`**: Menyimpan data habit dengan tipe `DAILY` atau `WEEKLY` serta target frekuensi. Memiliki relasi cascade ke `users`.
4. **`habit_logs`**: Mencatat setiap penyelesaian habit. Habit harian dapat memiliki beberapa catatan pada tanggal yang sama hingga target frekuensinya tercapai; habit mingguan tetap hanya dapat dicatat sekali per hari.

Pada basis data lama, batas satu catatan per hari dihapus otomatis saat penyelesaian habit pertama kali disimpan setelah aplikasi diperbarui.

---

## 8. Penerapan Konsep OOP

Penerapan Object-Oriented Programming merupakan komponen fundamental dalam aplikasi ini:

### A. Abstract Class (`Habit.java`)
`Habit` didefinisikan sebagai kelas abstrak murni yang menjadi *blueprint* untuk semua variasi habit:
```java
public abstract class Habit {
    private int idHabit;
    private int userId;
    private String namaHabit;
    private String deskripsi;
    private Category category;
    private int target;
    private LocalDateTime createdAt;
    private boolean active;

    // Abstract methods wajib diimplementasikan oleh turunan
    public abstract double getProgress();
    public abstract String getHabitType();
    
    // Concrete methods & getters/setters...
}
```

### B. Inheritance (`DailyHabit` & `WeeklyHabit`)
Dua kelas turunan mewarisi atribut umum dari `Habit` dan menyediakan spesialisasi:
1. `DailyHabit extends Habit`: Mengkhususkan diri pada pencapaian harian.
2. `WeeklyHabit extends Habit`: Mengkhususkan diri pada akumulasi frekuensi dalam satu minggu kalender (Senin–Minggu).

### C. Polymorphism
Method `getProgress()` dan `getHabitType()` diimplementasikan secara berbeda (*Dynamic Method Dispatch*):
```java
// Implementasi pada DailyHabit:
@Override
public double getProgress() {
    if (getTarget() <= 0) return 0.0;
    int current = getCompletedCount();
    if (current == 0 && isCompletedToday()) current = 1;
    return Math.min(100.0, ((double) current / getTarget()) * 100.0);
}

// Implementasi pada WeeklyHabit:
@Override
public double getProgress() {
    if (getTarget() <= 0) return 0.0;
    // Berdasarkan total penyelesaian selama seminggu penuh
    return Math.min(100.0, ((double) getCompletedCount() / getTarget()) * 100.0);
}
```

**Bukti Penggunaan Polymorphic Reference:**
```java
Habit h1 = new DailyHabit(1, "Baca Buku", "30 Menit", cat, 1);
Habit h2 = new WeeklyHabit(1, "Gym Workout", "4 sesi", cat, 4);

// Keduanya diproses melalui referensi parent Habit yang sama,
// namun menghasilkan nilai persentase progres yang berbeda sesuai jenisnya!
double prog1 = h1.getProgress();
double prog2 = h2.getProgress();
```

### D. Encapsulation
- Seluruh atribut model dideklarasikan `private`.
- Akses dan modifikasi state internal dilakukan melalui *getter* dan *setter*.
- Validasi data diterapkan ketat di level Service dan Utility sebelum state diubah (`ValidationUtils.requirePositive(target, "Target")`).

---

## 9. Panduan Instalasi & Persiapan PostgreSQL

### A. Instalasi PostgreSQL
- **macOS (via Homebrew)**:
  ```bash
  brew install postgresql@16
  brew services start postgresql@16
  ```
- **Windows / Linux**:
  Download dan install dari situs resmi [postgresql.org/download](https://www.postgresql.org/download/).

### B. Membuat Database & Eksekusi Skema
Buka terminal dan jalankan:
```bash
# Buat database
createdb daily_habit_tracker

# Eksekusi skrip schema.sql yang telah disediakan
psql -d daily_habit_tracker -f database/schema.sql
```

---

## 10. Konfigurasi Koneksi Database

Aplikasi mendukung konfigurasi fleksibel melalui **Environment Variables** atau fallback file **`src/main/resources/application.properties`**.

### Opsi 1: Menggunakan Environment Variables
```bash
export DB_HOST=localhost
export DB_PORT=5432
export DB_NAME=daily_habit_tracker
export DB_USER=postgres
export DB_PASSWORD=rahasia
```

### Opsi 2: Menggunakan `application.properties`
Sesuaikan isi file `src/main/resources/application.properties`:
```properties
db.host=localhost
db.port=5432
db.name=daily_habit_tracker
db.user=postgres
db.password=rahasia
```

---

## 11. Cara Menjalankan Aplikasi & Pengujian

### A. Kompilasi Proyek
```bash
mvn clean compile
```

### B. Menjalankan Suite Uji Otomatis (Testing)
Untuk memastikan seluruh layer database, autentikasi, model OOP, dan isolasi data berfungsi sempurna:
```bash
mvn test
```

### C. Menjalankan Aplikasi Desktop
```bash
mvn exec:java
```
Aplikasi akan membuka jendela login modern di layar desktop Anda.

---

## 12. Dokumentasi Visual / Screenshot Aplikasi

Hasil tangkapan layar tampilan antarmuka tersedia di folder `screenshots/`:

| Tampilan | File Gambar | Deskripsi |
| :--- | :--- | :--- |
| **Login Screen** | `screenshots/01_login_screen.png` | Layar autentikasi masuk dengan logo kustom dan field terenkripsi |
| **Register Screen** | `screenshots/02_register_screen.png` | Layar pendaftaran pengguna baru dengan validasi instan |
| **Dashboard Utama** | `screenshots/03_dashboard_screen.png` | Dashboard navigasi sidebar, kartu metrik, progres harian, dan ringkasan aktivitas |

---

## 13. Kesimpulan & Penutup
Aplikasi **Daily Habit Tracker** telah berhasil dikembangkan secara tuntas, mencakup arsitektur MVC yang modular, integrasi database PostgreSQL yang aman menggunakan PreparedStatement, penerapan konsep OOP (Abstract Class, Inheritance, Polymorphism, Encapsulation) secara nyata, serta desain antarmuka Java Swing modern yang responsif dan siap dipresentasikan.
