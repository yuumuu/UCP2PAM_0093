# Checklist Kepatuhan Ketentuan UCP 2 PAM 2026

Dokumen ini merangkum seluruh aturan dari `Ketentuan UCP 2 PAM 2026.pdf` agar tidak ada syarat administratif maupun teknis yang terlewat.

---

## 1. Jadwal & Tenggat Waktu Pengerjaan

| Kelas | Mulai | Batas Akhir Pengumpulan |
| --- | --- | --- |
| **B, E, C** | 3 Desember 2026 | **9 Desember 2026, pukul 21:00 WIB** |
| **A, D** | 4 Desember 2026 | **10 Desember 2026, pukul 21:00 WIB** |

- **Tidak ada toleransi waktu tambahan** tanpa alasan yang valid.

---

## 2. Ketentuan Repository & GitHub

- [ ] **Nama Repository**: `UCP2PAM_4NIMBELAKANG` (ganti `4NIMBELAKANG` dengan 4 digit terakhir NIM Anda).
- [ ] **Visibilitas Repository**: **Public**.
- [ ] **Branch `main`**:
  - Berisi dokumentasi **source code Kotlin Mobile App** (`D:/Dev/Android/TernakKu`).
  - Minimal **15 commit** yang rapi dan mencerminkan progres pengembangan (misal: setup Gradle & Manifest, model & API service, TokenManager & AuthInterceptor, AuthViewModel, Login/Register UI, HewanViewModel, CRUDS screens, Navigation Compose, error handling & polish).
- [ ] **Branch `backend`**:
  - Berisi dokumentasi **source code RESTful backend** (`D:/Dev/JavaScript/ternak-be`).
  - Minimal **1 commit**.
  - Pastikan file `.env` berisi konfigurasi lokal yang sesuai atau tidak membocorkan kredensial produksi, dan `node_modules` tetap di-ignore oleh `.gitignore`.

---

## 3. Ketentuan Penggunaan AI & Pengumpulan MyKlass

- [ ] Diperbolehkan menggunakan bantuan AI dengan syarat **melampirkan dokumentasi prompting dalam bentuk dokumen Word (`.docx`)**.
- [ ] Kumpulkan dokumen Word prompting tersebut di **MyKlass** sesuai jadwal kelas.

---

## 4. Checklist Fitur & Arsitektur Aplikasi

- [ ] **Backend (`ternak-be`)**:
  - [ ] Dependencies terpasang (`npm install` / `node_modules` lengkap).
  - [ ] MySQL berjalan dan database `ternak` tersedia (tabel `accounts` & `hewans` tersinkronisasi Sequelize).
  - [ ] Endpoint `/health` merespons `200 OK` (`status: UP`, `database: Connected`).
  - [ ] Middleware JWT aktif memproteksi semua endpoint `/api/v1/hewan`.
- [ ] **Android (`TernakKu`)**:
  - [ ] Arsitektur **MVVM** (`Model`, `View/Compose`, `ViewModel`, `Repository`).
  - [ ] Navigasi menggunakan **Navigation Compose**.
  - [ ] Fitur **Login** (dan **Register**) bekerja dengan backend dan menyimpan token JWT.
  - [ ] Implementasi **2 layer keamanan**: *Authentication* (verifikasi identitas login/register) dan *Authorization* (penyisipan `Bearer <token>` & penolakan/redirect saat token tidak valid atau `401`/`403`).
  - [ ] Fitur **CRUDS** Katalog Hewan berjalan end-to-end:
    - [ ] **Create**: Tambah hewan baru dan tersimpan ke MySQL.
    - [ ] **Read**: Tampilkan daftar & detail hewan dari MySQL.
    - [ ] **Update**: Ubah data hewan & status (`tersedia`/`terjual`).
    - [ ] **Delete**: Hapus data hewan dengan aman.
    - [ ] **Search**: Pencarian data katalog hewan.
  - [ ] Penanganan error komprehensif (validasi input, kredensial salah, duplikasi akun, server offline, token expired).

---

## 5. Teknis Pelaksanaan Presentasi & Demo Ujian

- [ ] Cek jadwal presentasi secara berkala di **MyKlass** (*be aware* setiap 2 menit sebelum giliran presentasi).
- [ ] **Wajib sudah dalam keadaan RUNNING** saat memasuki ruang ujian:
  1. Service **MySQL** aktif.
  2. Server **Backend (`ternak-be`)** sudah berjalan (`npm start` atau `npm run dev` pada port `3000`).
  3. **Emulator / Perangkat Android** sudah terbuka dengan aplikasi **TernakKu** ter-install dan siap didemokan.
- [ ] Alokasi waktu presentasi total **20 menit**:
  - **5 menit**: Demonstrasi project (Login/Register, proteksi JWT, Create, Read, Update, Delete, Search, dan sinkronisasi data).
  - **15 menit**: Tanya jawab (pahami alur MVVM, Navigation Compose, model Sequelize `Account` & `Hewan`, cara kerja middleware JWT, serta error handling).
- [ ] **Tidak ada toleransi keterlambatan** (terlambat masuk ruang ujian akan dijadwalkan ulang sesuai ketentuan MyKlass).
