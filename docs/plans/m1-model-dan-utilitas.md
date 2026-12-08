# Milestone 1 — Model DTO, Parser Error, Validasi & Formatter

**Tanggal Rencana:** 5 Desember 2026  
**Target:** Menyediakan representasi data yang cocok 100% dengan kontrak REST API `ternak-be`, parser dua format error JSON, validasi input *client-side*, dan pemformatan Rupiah/tanggal Indonesia.

---

## 1. Pemetaan Model Data (`data/model/`)

1. **AuthModels.kt**:
   - `LoginRequest(email, password)` & `RegisterRequest(username, email, password)`.
   - `UserDto(id, username, email?, createdAt?, updatedAt?)` dipakai bersama pada `LoginResponse.user` dan `RegisterResponse.data`.
2. **HewanModels.kt**:
   - `HewanStatus`: konstanta `TERSEDIA = "tersedia"` dan `TERJUAL = "terjual"`.
   - `HewanDto`: menggunakan `@SerializedName("tanggal_lahir")` agar nama properti Kotlin tetap *camelCase* (`tanggalLahir`) namun serialisasi JSON sesuai kolom MySQL `tanggal_lahir`.
   - `HewanRequest`: payload untuk `POST /api/v1/hewan` dan `PUT /api/v1/hewan/:id`.
   - `HewanListResponse`, `HewanSingleResponse`, `BaseMessageResponse`.

---

## 2. Penanganan Error Dua Format (`ApiErrorParser.kt`)

Berdasarkan temuan di [API_CONTRACT.md](../API_CONTRACT.md), backend menghasilkan dua struktur error JSON yang berbeda:
1. Array `errors[]` dari `express-validator` pada `POST /api/v1/auth/register` (`{ success: false, errors: [{ msg, path }] }`).
2. Field `message` dari service/controller dan `authMiddleware` (`{ message }` atau `{ success: false, message }`).

`ApiErrorParser` membaca `errorBody` dengan urutan prioritas `errors[]` → `message` → fallback kode HTTP (`400`, `401`, `403`, `404`, `500`, `503`), serta mengonversi `ConnectException`, `SocketTimeoutException`, dan `UnknownHostException` ke pesan ramah pengguna.

---

## 3. Validasi Input & Formatter (`util/`)

- **`Validators.kt`**:
  - Memakai `Regex` Kotlin murni untuk email (bukan `android.util.Patterns`) agar tetap dapat diuji langsung lewat JVM unit test.
  - Register: `username` minimal 3 karakter tanpa spasi, `email` valid, `password` minimal 8 karakter.
  - Form Hewan (wajib karena middleware validasi hewan belum dipasang di route backend): `nama` & `jenis` tidak kosong, `tanggal_lahir` opsional atau valid `YYYY-MM-DD` (tidak melebihi tanggal hari ini), `harga` bilangan bulat positif (`> 0`), dan `status` hanya `"tersedia"` atau `"terjual"`.
- **`Formatters.kt`**:
  - `formatRupiah`: pemformatan ribuan bertitik secara deterministik (`Rp 25.000.000`).
  - `formatTanggalIndonesia` & `hitungUsiaSingkat`: tampilan tanggal ramah pengguna (contoh `"20 Mei 2023"`) dan perkiraan umur ternak.

---

## 4. Rencana Commit Milestone 1

1. `feat(model): add auth and hewan DTO models with m1 plan`
2. `feat(util): implement API error parser, input validators, and Indonesian formatters`
