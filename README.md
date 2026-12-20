# 🏥 MedQueue Hospital - Android Appointment & Queue Reservation System

Aplikasi Sistem Reservasi Janji Temu Medis dan Tiket Antrean Digital Rumah Sakit Berbasis Android (Java + Material Design 3) yang Terintegrasi dengan **Firebase Authentication** dan **Cloud Firestore Database**.

![Android](https://img.shields.io/badge/Platform-Android-green.svg)
![Language](https://img.shields.io/badge/Language-Java-orange.svg)
![UI](https://img.shields.io/badge/Design-Material%20Design%203-blue.svg)
![Backend](https://img.shields.io/badge/Database-Cloud%20Firestore-yellow.svg)
![Auth](https://img.shields.io/badge/Auth-Firebase%20Authentication-red.svg)

---

## 📌 Rincian Proyek

* **Nama Aplikasi**: MedQueue Hospital
* **Package**: `com.mobappdev.hospitalappointment`
* **Arsitektur**: Model-View-Controller (MVC) / ViewBinding Native
* **Minimum SDK**: API 24 (Android 7.0 Nougat)
* **Target SDK**: API 37 (Android 15)

---

## 🚀 Fitur-Fitur Utama

### 👥 1. Alur Pasien (Patient Side)
* **Pilihan Peran Masuk (Role Selection Entry)**: Tampilan awal yang bersih memungkinkan pengguna memilih peran **"Pasien"** atau **"Admin"** secara fleksibel.
* **Otentikasi & Profil**:
  * Pendaftaran akun baru (`RegisterActivity`) yang menyimpan profil lengkap ke Firestore `users/{uid}` dengan peran default `role = "patient"`.
  * Login berbasis email & kata sandi (`LoginActivity`) via Firebase Auth.
* **Dashboard Utama (`MainActivity`)**:
  * Menyambut nama pasien secara dinamis dari Firestore.
  * Kartu janji temu aktif mendatang (*Menunggu Verifikasi* atau *Disetujui*).
  * Grid informasi layanan spesialis (*Poli Umum, Poli Gigi, Poli Anak, Poli Penyakit Dalam*).
* **Formulir Janji Temu (`BookingFormActivity`)**:
  * **5 Komponen Utama UI**: Text Input (Nama, Telp, Keluhan), Password Konfirmasi/PIN, Selection (Dropdown Poliklinik, DatePicker Tanggal Kunjungan, Slot Jam Waktu), RadioGroup (Jenis Kunjungan), dan Checkbox (Persetujuan Syarat RS).
  * **Penomoran Antrean Otomatis**: Menghasilkan kode antrean otomatis (contoh: `U-102`, `G-005`, `A-001`) dan pemetaan Dokter Spesialis.
  * Menyimpan reservasi baru ke Firestore `appointments` dengan status awal `"Menunggu Verifikasi"`.
* **Tiket Antrean Digital (`TicketDetailActivity`)**:
  * Menampilkan kartu tiket antrean dengan nomor antrean besar, badge status berlabel warna, rincian jadwal, dan catatan penolakan jika permohonan ditolak oleh admin.
* **Riwayat Janji Temu (`HistoryActivity` & `AppointmentAdapter`)**:
  * Daftar seluruh riwayat reservasi berbasis `RecyclerView`.
  * Menampilkan badge warna status (*Menunggu Verifikasi, Disetujui, Ditolak, Dibatalkan*).
  * Fitur pembatalan janji temu langsung oleh pasien untuk reservasi aktif.

---

### 🛡️ 2. Alur Admin / Petugas RS (Admin Side)
* **Akses Cepat Kata Sandi Admin**:
  * Verifikasi kata sandi khusus admin (`admin123`) via dialog prompt tanpa memerlukan pendaftaran akun email.
* **Dashboard Verifikasi Admin (`AdminDashboardActivity`)**:
  * Filter Chips berdasarkan status (*Semua, Menunggu Verifikasi, Disetujui, Ditolak, Dibatalkan*).
  * Menampilkan seluruh daftar permohonan reservasi pasien secara real-time.
* **Pemeriksaan Bentrok & Ketersediaan Dokter (`AdminVerifyActivity`)**:
  * **Pencegahan Double Booking**: Otomatis mendeteksi jika slot waktu & dokter yang dipilih sudah terpakai oleh pasien lain pada tanggal tersebut.
  * **Banner Status Peringatan**: Menampilkan peringatan merah bentrok jadwal beserta nomor antrean dan nama pasien yang berbenturan.
  * **Penyesuaian Jadwal (Reschedule/Re-assign)**: Admin dapat mengubah slot waktu atau mengganti dokter spesialis secara langsung sebelum menyetujui.
* **Aksi Verifikasi**:
  * **Setujui Jadwal**: Mengubah status ke `"Disetujui"` dan mencatat timestamp `verifiedAt`.
  * **Tolak Jadwal**: Mewajibkan pengisian alasan penolakan (`rejectionReason`) yang terkirim ke tiket pasien.

---

## 🗄️ Skema Database Cloud Firestore

### Koleksi `users`
| Field | Tipe Data | Deskripsi |
| :--- | :--- | :--- |
| `uid` | String | User ID unik dari Firebase Auth |
| `fullName` | String | Nama lengkap pasien |
| `email` | String | Alamat email |
| `phone` | String | Nomor telepon / WhatsApp |
| `role` | String | Peran pengguna (`"patient"` / `"admin"`) |
| `createdAt` | Timestamp | Tanggal pembuatan akun |

### Koleksi `appointments`
| Field | Tipe Data | Deskripsi |
| :--- | :--- | :--- |
| `appointmentId` | String | ID dokumen unik reservasi |
| `userId` | String | Foreign key UID milik pasien |
| `patientName` | String | Nama pasien pada formulir |
| `phone` | String | Nomor telepon aktif pasien |
| `department` | String | Poliklinik yang dipilih |
| `doctorName` | String | Dokter spesialis yang ditugaskan |
| `visitDate` | String | Tanggal kunjungan (`YYYY-MM-DD`) |
| `timeSlot` | String | Slot waktu kunjungan (`08:00 - 10:00`, dsb) |
| `visitType` | String | Jenis kunjungan (*Kunjungan Pertama / Kontrol Lanjutan*) |
| `complaint` | String | Keluhan medis pasien |
| `queueNumber` | String | Nomor antrean otomatis (contoh: `U-102`) |
| `status` | String | Status (`Menunggu Verifikasi`, `Disetujui`, `Ditolak`, `Dibatalkan`) |
| `rejectionReason`| String | Catatan alasan jika reservasi ditolak admin |
| `createdAt` | Timestamp | Waktu pengajuan reservasi |
| `verifiedAt` | Timestamp | Waktu verifikasi oleh admin |

---

## 🔑 Kredensial Pengujian (Testing Credentials)

* 🛡️ **Akses Admin**:
  * Pilih Peran **"Admin"** di layar awal $\rightarrow$ Masukkan Kata Sandi: `admin123`
* 👤 **Akses Pasien**:
  * Pilih Peran **"Pasien"** di layar awal $\rightarrow$ Buat akun baru di menu Daftar atau gunakan akun terdaftar.

---

## 💻 Cara Menjalankan Proyek

1. Clone repository ini ke komputer Anda:
   ```bash
   git clone https://github.com/Putri-mahardika/hospitalappointment.git
   ```
2. Buka Android Studio dan pilih **Open An Existing Project** $\rightarrow$ arahkan ke folder `hospitalappointment`.
3. Tunggu hingga proses **Gradle Sync** selesai.
4. Jalankan aplikasi pada **Emulator Android** atau **Perangkat Fisik (Physical Device)**.

---

## ✒️ Lisensi & Pengembang

Dikembangkan untuk Tugas Mata Kuliah Mobile Application Development (MAD).
* **Package Name**: `com.mobappdev.hospitalappointment`
* **Repository**: [https://github.com/Putri-mahardika/hospitalappointment](https://github.com/Putri-mahardika/hospitalappointment)
