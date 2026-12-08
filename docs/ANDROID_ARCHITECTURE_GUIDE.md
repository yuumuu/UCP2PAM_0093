# Panduan Arsitektur & Implementasi Android — TernakKu

Panduan ini menyesuaikan kebutuhan **Ketentuan UCP 2 PAM 2026** dengan kondisi proyek Android di `D:/Dev/Android/TernakKu` dan kontrak backend `ternak-be`.

---

## 1. Kebutuhan Teknis Wajib (dari Ketentuan UCP 2)

1. **Arsitektur**: **MVVM (Model - View - ViewModel)** yang memisahkan layer data, state UI, dan tampilan Compose.
2. **Navigasi**: **Jetpack Navigation Compose** untuk alur antar layar serta proteksi rute terautentikasi.
3. **Keamanan 2 Lapis (Authentication & Authorization)**:
   - **Authentication**: Login (dan Register) menggunakan email & password untuk mendapatkan **JWT Token**.
   - **Authorization**: Token JWT disimpan secara aman di perangkat dan otomatis disisipkan ke setiap request `/api/v1/hewan/**` melalui header `Authorization: Bearer <token>`. Jika server membalas `401` atau `403`, sesi dianggap tidak valid/kadaluarsa dan pengguna diarahkan kembali ke layar Login.
4. **Fungsionalitas CRUDS Manajemen Ternak**:
   - **C**reate: Tambah data hewan (`POST /api/v1/hewan`).
   - **R**ead: Tampilkan daftar katalog hewan (`GET /api/v1/hewan`) dan detail hewan (`GET /api/v1/hewan/:id`).
   - **U**pdate: Ubah data hewan termasuk status `'tersedia'` / `'terjual'` (`PUT /api/v1/hewan/:id`).
   - **D**elete: Hapus data hewan dengan dialog konfirmasi (`DELETE /api/v1/hewan/:id`).
   - **S**earch: Pencarian katalog secara real-time di sisi client (`nama`, `jenis`, dan filter `status`) karena backend belum menyediakan query search.
5. **Sinkronisasi Data & Penanganan Error Komprehensif**:
   - Setelah Create/Update/Delete berhasil, perbarui state UI atau muat ulang daftar (`refresh`) agar data selalu sinkron dengan MySQL.
   - Tangani error validasi (`400`), auth gagal (`401`), token kadaluarsa (`403`), data tidak ditemukan (`404`), server down (`500`/`503`), serta error jaringan (`IOException` / timeout).

---

## 2. Konfigurasi Awal Proyek (`TernakKu`)

Proyek saat ini menggunakan **AGP `9.5.3`**, **Kotlin `2.2.10`**, **Compose BOM `2026.02.01`**, dan `minSdk = 26`.

### 2.1 Izin & Cleartext Traffic (`app/src/main/AndroidManifest.xml`)
Tambahkan izin internet dan `android:usesCleartextTraffic="true"` agar Android dapat menghubungi backend lokal HTTP (`http://10.0.2.2:3000`):

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <uses-permission android:name="android.permission.INTERNET" />

    <application
        android:usesCleartextTraffic="true"
        ... >
```

### 2.2 Dependensi yang Direkomendasikan (`gradle/libs.versions.toml` & `app/build.gradle.kts`)
Saat ini `libs.versions.toml` baru berisi library dasar Compose. Tambahkan dependensi berikut sesuai kebutuhan MVVM + Networking + Navigation Compose:

- **Navigation Compose**: `androidx.navigation:navigation-compose`
- **Lifecycle ViewModel Compose**: `androidx.lifecycle:lifecycle-viewmodel-compose`, `androidx.lifecycle:lifecycle-runtime-compose`
- **Networking**: `com.squareup.retrofit2:retrofit`, `com.squareup.retrofit2:converter-gson`, `com.squareup.okhttp3:okhttp`, `com.squareup.okhttp3:logging-interceptor`
- **Local Session Storage**: `androidx.datastore:datastore-preferences` (atau `androidx.security:security-crypto` untuk `EncryptedSharedPreferences`)
- **Material Icons Extended** (opsional untuk ikon ternak/search/logout): `androidx.compose.material:material-icons-extended`

---

## 3. Struktur Paket MVVM yang Disarankan

Di dalam `app/src/main/java/com/example/ternakku/`:

```text
com.example.ternakku/
├── data/
│   ├── local/
│   │   └── TokenManager.kt          # Simpan/baca/hapus JWT token & info user (id, username)
│   ├── remote/
│   │   ├── ApiClient.kt             # Builder Retrofit + OkHttp + AuthInterceptor
│   │   ├── AuthInterceptor.kt       # Sisipkan "Authorization: Bearer <token>" & deteksi 401/403
│   │   ├── AuthApiService.kt        # POST /api/v1/auth/login & /register
│   │   └── HewanApiService.kt       # GET, POST, PUT, DELETE /api/v1/hewan
│   ├── model/
│   │   ├── AuthModels.kt            # LoginRequest, RegisterRequest, LoginResponse, RegisterResponse, UserDto
│   │   ├── HewanModels.kt           # HewanDto, HewanRequest, HewanListResponse, HewanSingleResponse, BaseMessageResponse
│   │   └── ApiErrorParser.kt        # Helper parse { message } dan { success, errors[] }
│   └── repository/
│       ├── AuthRepository.kt        # Abstraksi auth + penyimpanan token
│       └── HewanRepository.kt       # Abstraksi CRUDS + mapping Result<T>
├── ui/
│   ├── navigation/
│   │   ├── Screen.kt                # Sealed class / routes: Login, Register, HewanList, HewanDetail, HewanForm
│   │   └── TernakNavGraph.kt        # NavHost dengan pengecekan token awal
│   ├── state/
│   │   └── UiState.kt               # Sealed interface Loading / Success / Error / Idle
│   ├── viewmodel/
│   │   ├── AuthViewModel.kt         # State login, register, validasi form, logout
│   │   └── HewanViewModel.kt        # State list, searchQuery, filterStatus, detail, create/update/delete
│   ├── screens/
│   │   ├── LoginScreen.kt
│   │   ├── RegisterScreen.kt
│   │   ├── HewanListScreen.kt       # Search bar, filter status (Semua/Tersedia/Terjual), FAB tambah, logout
│   │   ├── HewanDetailScreen.kt     # Detail lengkap + tombol Edit & Hapus (konfirmasi dialog)
│   │   └── HewanFormScreen.kt       # Form Tambah/Edit (validasi nama, jenis, tanggal_lahir YYYY-MM-DD, harga, status)
│   ├── components/                  # Komponen reusable (HewanCard, StatusBadge, LoadingOverlay, ErrorBanner)
│   └── theme/                       # Sudah tersedia: Color.kt, Theme.kt, Type.kt
└── MainActivity.kt
```

---

## 4. Desain Layer Keamanan & Alur Data

### 4.1 Dua Layer Keamanan (Authentication & Authorization)
1. **Authentication Layer (`AuthRepository` + `TokenManager`)**:
   - Pengguna login melalui `POST /api/v1/auth/login` (atau daftar via `POST /api/v1/auth/register` lalu login).
   - Server mengembalikan `token` JWT dan objek `user { id, username }`.
   - `TokenManager` menyimpan token dan data user secara persisten agar sesi tetap aktif saat aplikasi dibuka ulang.
   - Saat aplikasi mulai (`TernakNavGraph`), cek apakah token tersedia:
     - Jika **ada** -> arahkan ke `HewanList` (dan verifikasi ketika fetch `GET /api/v1/hewan`).
     - Jika **kosong** -> arahkan ke `Login`.
2. **Authorization Layer (`AuthInterceptor` + Global Unauthorized Event)**:
   - Setiap request ke `/api/v1/hewan/**` melewati `AuthInterceptor` yang menambahkan header:
     `Authorization: Bearer <token>`
   - Jika response HTTP berstatus **`401`** (token hilang) atau **`403`** (token tidak valid / expired setelah 1 hari):
     - Hapus token dari `TokenManager`.
     - Emit event sesi berakhir (`SharedFlow<Unit>`) agar `NavController` membersihkan backstack dan memindahkan pengguna ke layar `Login` dengan pesan informasi.

### 4.2 Penanganan Error (`ApiErrorParser`)
Backend mengembalikan dua format error JSON yang berbeda. Helper parser di Android sebaiknya membaca `response.errorBody()?.string()` dengan urutan:
1. Cek apakah ada array `errors` (`express-validator` pada `/auth/register`): gabungkan pesan `errors[0].msg` (atau seluruh `msg`).
2. Jika tidak, cek field `message`: tampilkan `message` dari backend (misal `"Password salah"`, `"Email sudah digunakan"`, `"Hewan tidak ditemukan"`).
3. Jika parsing gagal atau exception jaringan terjadi (`ConnectException`, `SocketTimeoutException`), tampilkan pesan ramah pengguna (misal `"Tidak dapat terhubung ke server. Pastikan backend berjalan di port 3000."`).

### 4.3 Validasi Form di Sisi Client (Menyamai Backend)
- **Register**:
  - `username`: minimal 3 karakter, tanpa spasi (`!username.contains(" ")`).
  - `email`: format email valid (`Patterns.EMAIL_ADDRESS`).
  - `password`: minimal 8 karakter.
- **Form Hewan (Create / Update)**:
  - `nama`: tidak boleh kosong.
  - `jenis`: tidak boleh kosong (bisa berupa input teks atau dropdown + custom, misal Sapi, Kambing, Domba, Ayam).
  - `tanggal_lahir`: opsional atau jika diisi wajib format `YYYY-MM-DD` (disarankan menggunakan `DatePickerDialog` Material 3 lalu diformat ke `LocalDate` ISO `yyyy-MM-dd`).
  - `harga`: angka bulat positif (`> 0`), tampilkan format Rupiah (`Rp 25.000.000`) pada UI, namun kirim `Int` murni ke API.
  - `status`: pilih salah satu dari `"tersedia"` atau `"terjual"` (default `"tersedia"`).

---

## 5. Alur Navigasi (Navigation Compose)

```text
[Start] --> cek TokenManager
   ├── (Token kosong) ──> LoginScreen <──> RegisterScreen
   └── (Token ada)    ──> HewanListScreen
                             ├── Search & Filter Status (client-side di HewanViewModel)
                             ├── Tap Item ──> HewanDetailScreen(hewanId)
                             │                   ├── Edit ──> HewanFormScreen(hewanId)
                             │                   └── Delete ──> Konfirmasi ──> balik ke HewanListScreen
                             ├── FAB (+) ──> HewanFormScreen(hewanId = null)
                             └── Logout  ──> hapus token ──> LoginScreen (popUpTo inclusive)
```

Pastikan setelah `Login` berhasil atau `Logout` dilakukan, backstack dibersihkan (`popUpTo(...) { inclusive = true }`) sehingga menekan tombol **Back** di `HewanListScreen` tidak mengembalikan pengguna ke `LoginScreen` (dan sebaliknya saat sudah logout).
