# Milestone 5 — Pengujian Unit, Verifikasi Build & Panduan Demo Emulator

**Tanggal Rencana:** 8 Desember 2026  
**Target:** Memastikan seluruh logika aplikasi terverifikasi lewat unit test JVM, APK debug ter-compile tanpa error, serta menyiapkan panduan uji *end-to-end* di Android Emulator bersama backend `ternak-be`.

---

## 1. Cakupan Unit Test (`app/src/test/java/com/example/ternakku/`)

1. **`ApiErrorParserTest.kt`**:
   - Parsing payload error array `errors[]` (`express-validator` saat register).
   - Parsing payload `{ message }` dan `{ success: false, message }`.
   - Fallback kode status HTTP (`400`, `401`, `403`, `404`, `500`, `503`) dan pemetaan `ConnectException` / `SocketTimeoutException`.
2. **`ValidatorsTest.kt`**:
   - Aturan `username` (min 3 karakter, tanpa spasi), `email`, `password` (min 8 karakter).
   - Aturan form hewan (`nama`, `jenis`, `tanggal_lahir` `YYYY-MM-DD` & batas tanggal hari ini, `harga > 0`, `status`).
3. **`FormattersTest.kt`**:
   - Format Rupiah (`25000000` → `"Rp 25.000.000"`).
   - Format tanggal Indonesia (`"2023-05-20"` → `"20 Mei 2023"`) dan estimasi usia singkat.
4. **`AuthViewModelTest.kt`**:
   - Validasi form lokal sebelum request API, alur Login sukses/gagal, Register sukses/gagal, dan Logout memakai *fake* `AuthRepository`.
5. **`HewanViewModelTest.kt`**:
   - Memuat daftar ternak, pencarian *client-side* berdasarkan `nama` & `jenis`, filter `StatusFilter`, ringkasan statistik, serta sinkronisasi daftar setelah Create, Update, dan Delete memakai *fake* `HewanRepository`.

---

## 2. Verifikasi Build & Test Otomatis

```powershell
.\gradlew.bat testDebugUnitTest --no-daemon
.\gradlew.bat assembleDebug --no-daemon
```

---

## 3. Checklist Demo End-to-End di Android Emulator

1. Pastikan **MySQL** aktif dan **ternak-be** berjalan di port `3000` (`GET http://localhost:3000/health` → `"status": "UP"`, `"database": "Connected"`).
2. Jalankan aplikasi **TernakKu** di Android Emulator (`http://10.0.2.2:3000/`).
3. Uji alur **Register** → **Login** → **Persistensi Sesi** (tutup & buka ulang app) → **CRUDS** (Create, Read List & Detail, Search & Filter, Update status `tersedia`/`terjual`, Delete + konfirmasi) → **Logout** & **Error Jaringan** (matikan backend sementara).

---

## 4. Commit Milestone 5

1. `test: add unit tests for error parser, validators, formatters, ViewModels, and m5 plan`
