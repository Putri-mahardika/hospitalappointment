# Laporan Proyek Aplikasi MedQueue Hospital

**Aplikasi Sistem Reservasi & Janji Temu Rumah Sakit Berbasis Android**  
**Package:** `com.mobappdev.hospitalappointment`  
**Bahasa & Framework:** Java, XML Layouts (Material Design 3), Firebase Auth & Cloud Firestore  

---

## 1. Ringkasan Eksekutif

Aplikasi **MedQueue Hospital** adalah sistem reservasi antrean dan janji temu medis berbasis Android yang dirancang untuk memudahkan pasien dalam mendaftar, memilih poliklinik spesialis, memilih tanggal dan slot waktu kunjungan, mengelola tiket antrean digital, serta melihat riwayat reservasi secara real-time.

Aplikasi ini mengintegrasikan **Firebase Authentication** untuk manajemen akun pengakses dan **Cloud Firestore Database** untuk penyimpanan data profil pengguna dan dokumen janji temu secara aman dan terstruktur.

---

## 2. Arsitektur & Teknologi

| Komponen | Teknologi / Library yang Digunakan |
| :--- | :--- |
| **Bahasa Pemrograman** | Java (JDK 11) |
| **UI Framework** | Android XML Layouts dengan **Material Design 3 (M3)** |
| **UI Binding** | Android ViewBinding |
| **Otentikasi Pasien** | Firebase Authentication (Email & Password) |
| **Database** | Google Cloud Firestore (NoSQL Document Store) |
| **Arsitektur Aplikasi** | MVC / MVVM dengan Firestore Direct Repositories |
| **Minimum SDK** | API 24 (Android 7.0 Nougat) |
| **Target / Compile SDK** | API 37 (Android 15) |

---

## 3. Struktur Komponen & Fitur Aplikasi

- **SplashActivity**: Memeriksa sesi login Firebase Auth $\rightarrow$ navigasi ke Login/Main.
- **LoginActivity**: Otentikasi Email & Password via Firebase Auth.
- **RegisterActivity**: Pendaftaran akun baru & menyimpan profil pasien ke Firestore `users`.
- **MainActivity (Dashboard)**: Menyambut pasien, menampilkan janji temu aktif terbaru, grid layanan spesialis, serta tombol navigasi.
- **BookingFormActivity**: Form reservasi 5 komponen (Text Input, Password Confirmation, Selection/DatePicker, Radio Button, Checkbox Terms) & generate nomor antrean otomatis.
- **TicketDetailActivity**: Kartu tiket antrean digital dengan detail lengkap dan badge status.
- **HistoryActivity**: Daftar seluruh riwayat reservasi via `RecyclerView` dengan fitur pembatalan janji temu.

---

## 4. Rincian Activity & Alur Kerja (Workflow)

### 4.1. Splash Screen (`SplashActivity`)
- **Fungsi**: Layar pembuka aplikasi dengan logo rumah sakit dan branding *"MedQueue Hospital"*.
- **Logika Utama**: Memeriksa keberadaan sesi pengguna aktif via `FirebaseAuth.getInstance().getCurrentUser()`.
  - Jika pengguna sudah login $\rightarrow$ Navigasi ke `MainActivity`.
  - Jika belum login $\rightarrow$ Navigasi ke `LoginActivity`.

### 4.2. Otentikasi & Pendaftaran (`LoginActivity` & `RegisterActivity`)
- **`LoginActivity`**:
  - Input Email & Password dengan fitur toggle visibilitas kata sandi.
  - Otentikasi via `FirebaseAuth.signInWithEmailAndPassword()`.
  - Validasi error interaktif (format email valid & kata sandi minimal 6 karakter).
- **`RegisterActivity`**:
  - Input Nama Lengkap, Nomor Telepon/WhatsApp, Email, dan Kata Sandi.
  - Membuat pengguna baru via `FirebaseAuth.createUserWithEmailAndPassword()`.
  - Menyimpan data profil lengkap pasien ke koleksi Firestore `users/{uid}`.

### 4.3. Dashboard Pasien (`MainActivity`)
- **Welcome Header**: Menampilkan nama pasien secara dinamis (*"Halo, [Nama Pasien]"*) dari Firestore `users`.
- **Janji Temu Mendatang**: Menampilkan kartu reservasi aktif berstatus `"Terjadwal"` paling baru dari Firestore `appointments`.
- **Overview Poliklinik**: Grid informasi layanan spesialis (*Poli Umum, Poli Gigi, Poli Anak, Poli Penyakit Dalam*).
- **Navigasi Cepat**: Tombol untuk membuat janji temu baru, melihat riwayat, atau keluar (logout).

### 4.4. Formulir Reservasi (`BookingFormActivity`)
Formulir reservasi terlengkap yang mencakup **5 Komponen Utama UI**:
1. **Text Input**:
   - Nama Pasien (otomatis terisi dari profil/intent)
   - Nomor Telepon Aktif
   - Keluhan Medis Singkat (multiline)
2. **Password Input**: Input Password / PIN konfirmasi akun sebelum submit.
3. **Selection**:
   - Dropdown Poliklinik (*Poli Umum, Poli Gigi, Poli Anak, Poli Penyakit Dalam*)
   - Pemilih Tanggal Kunjungan (*DatePickerDialog* interaktif)
   - Dropdown Slot Waktu (*08:00 - 10:00, 10:00 - 12:00, 13:00 - 15:00*)
4. **Radio Button**: Jenis Kunjungan (*Kunjungan Pertama* vs *Kontrol Lanjutan*).
5. **Checkbox**: Persetujuan syarat & ketentuan rumah sakit serta ketepatan waktu.

> **Logika Penomoran Antrean & Dokter**:
> - Poliklinik otomatis memetakan dokter spesialis yang bertugas (contoh: Poli Umum $\rightarrow$ Dr. Andi Wijaya, Sp.PD).
> - Sistem meng-generate Nomor Antrean Otomatis sesuai kode prefix poliklinik (contoh: `U-102`, `G-005`, `A-001`).
> - Dokumen disimpan ke Firestore `appointments` dengan status default `"Terjadwal"`.

### 4.5. Tiket Antrean Digital (`TicketDetailActivity`)
- Menampilkan tiket fisik berbentuk digital dengan **Nomor Antrean besar**, Badge Status berlabel warna, Nama Pasien, Poli & Dokter, Tanggal & Jam, Jenis Kunjungan, serta Keluhan Medis.
- Dilengkapi tombol navigasi ke `HistoryActivity` dan `MainActivity`.

### 4.6. Riwayat Janji Temu (`HistoryActivity` & `AppointmentAdapter`)
- Menampilkan daftar seluruh reservasi pasien menggunakan `RecyclerView` yang diambil dari Firestore `appointments`.
- Hasil pencarian diurutkan secara in-memory di Java berdasarkan waktu pembuatan (`createdAt`) secara *descending*.
- **Aksi Pembatalan**: Setiap kartu berstatus `"Terjadwal"` menyediakan tombol *"Batalkan Janji Temu"* yang secara otomatis memperbarui status di Firestore menjadi `"Dibatalkan"`.

---

## 5. Struktur Database Cloud Firestore

### 5.1. Koleksi `users`
**Path Dokumen:** `users/{uid}`

| Field | Tipe Data | Deskripsi |
| :--- | :--- | :--- |
| `uid` | String | User ID dari Firebase Authentication |
| `fullName` | String | Nama lengkap pasien |
| `email` | String | Alamat email terdaftar |
| `phone` | String | Nomor telepon / WhatsApp |
| `createdAt` | Timestamp | Waktu pendaftaran akun |

### 5.2. Koleksi `appointments`
**Path Dokumen:** `appointments/{appointmentId}`

| Field | Tipe Data | Deskripsi |
| :--- | :--- | :--- |
| `appointmentId` | String | Unique ID dokumen janji temu |
| `userId` | String | Foreign key UID milik pasien |
| `patientName` | String | Nama pasien pada formulir booking |
| `phone` | String | Nomor telepon aktif pasien |
| `department` | String | Poliklinik yang dipilih |
| `doctorName` | String | Nama dokter spesialis yang ditugaskan |
| `visitDate` | String | Tanggal kunjungan (`YYYY-MM-DD`) |
| `timeSlot` | String | Slot jam kunjungan (`08:00 - 10:00`, dsb) |
| `visitType` | String | Jenis kunjungan (*Kunjungan Pertama / Kontrol Lanjutan*) |
| `complaint` | String | Keluhan medis pasien |
| `queueNumber` | String | Nomor antrean otomatis (contoh: `A-001`) |
| `status` | String | Status reservasi (`Terjadwal` / `Dibatalkan` / `Selesai`) |
| `createdAt` | Timestamp | Waktu pengajuan reservasi |

---

## 6. Desain Visual & Skema Warna (Material Design 3)

Aplikasi menggunakan tema medis modern berbasis warna **Medical Teal & Sky Blue**:
- **Primary Teal (`#00897B`)**: Digunakan untuk elemen utama, tombol utama, dan header.
- **Dark Teal (`#004D40`)**: Digunakan untuk header status bar & kartu selamat datang.
- **Sky Blue (`#0284C7`)**: Digunakan untuk aksen nomor antrean dan komponen seleksi.
- **Status Scheduled (`#0284C7` / `#E0F2FE`)**: Badge biru terang untuk antrean aktif.
- **Status Cancelled (`#DC2626` / `#FEE2E2`)**: Badge merah untuk janji temu dibatalkan.

---

## 7. Kesimpulan & Penutup

Seluruh kebutuhan **Tahap 1, Tahap 2, dan Tahap 3** dari proyek **MedQueue Hospital** telah selesai dibuat dan diverifikasi secara penuh:
1. Alur Otentikasi Pasien (Splash, Login, Register) berjalan lancar.
2. Dashboard Pasien & Form Janji Temu 5 Komponen lengkap dengan penomoran antrean otomatis.
3. Tiket Digital & Riwayat Janji Temu dengan fitur pembatalan realtime Firestore terintegrasi dengan baik.
4. Kode Java dan layout XML mengikuti praktik terbaik Android M3 tanpa kesalahan kompilasi.
