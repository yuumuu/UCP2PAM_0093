# Milestone 0 — Setup Proyek, Konfigurasi Build & Tema

**Tanggal Rencana:** 4 Desember 2026  
**Target:** Fondasi build Gradle, izin jaringan lokal emulator, aturan R8, dan sistem tema Material 3 **TernakKu**.

---

## 1. Tujuan Milestone

1. Menyiapkan seluruh dependensi yang diperlukan arsitektur **MVVM + Navigation Compose + Networking + Local Session Storage** pada proyek AGP `9.5.3` dan Kotlin `2.2.10`.
2. Membuka akses HTTP *cleartext* di `AndroidManifest.xml` agar Android Emulator dapat menghubungi backend lokal `ternak-be` (`http://10.0.2.2:3000/`).
3. Mengekspos `BuildConfig.BASE_URL` (default emulator, dapat di-*override* melalui `TERNAKKU_BASE_URL` di `local.properties` untuk perangkat fisik tanpa mengubah kode Git).
4. Menambahkan aturan R8 *keep* untuk DTO Gson agar build rilis tidak menghapus properti serialisasi JSON.
5. Menetapkan palet warna dan tipografi Material 3 bertema agraria/peternakan agar konsisten di seluruh layar.

---

## 2. Daftar Dependensi yang Ditambahkan (`gradle/libs.versions.toml`)

| Library | Versi | Fungsi |
| --- | --- | --- |
| `androidx.navigation:navigation-compose` | `2.10.2` | Navigasi deklaratif antar layar & proteksi rute |
| `androidx.lifecycle:lifecycle-viewmodel-compose` | `2.11.1` | Integrasi `ViewModel` dengan Compose |
| `androidx.lifecycle:lifecycle-runtime-compose` | `2.11.1` | `collectAsStateWithLifecycle()` aman terhadap siklus hidup |
| `androidx.datastore:datastore-preferences` | `1.3.0` | Penyimpanan token JWT & info pengguna secara persisten |
| `com.squareup.retrofit2:retrofit` & `converter-gson` | `2.11.0` | Klien REST API & serialisasi JSON |
| `com.squareup.okhttp3:okhttp` & `logging-interceptor` | `4.12.0` | HTTP transport, `AuthInterceptor`, & log debug |
| `androidx.compose.material:material-icons-extended` | BOM `2026.02.01` | Ikon UI Material tambahan |
| `org.jetbrains.kotlinx:kotlinx-coroutines-android` & `test` | `1.10.1` | Operasi asinkron & pengujian unit |

---

## 3. Keputusan Teknis

- **Dependency Injection Manual (`AppContainer`)**: Dipilih dibandingkan Hilt/KSP agar kompilasi ringan, stabil di AGP `9.5.3`, dan alur ketergantungannya mudah dijelaskan saat presentasi.
- **`dynamicColor = false` (Default)**: Memastikan palet warna hijau hutan & terakota **TernakKu** tetap konsisten di berbagai versi Android Emulator.
- **Git Hygiene**: Menambahkan `/.idea/` ke `.gitignore` agar file workspace lokal IDE tidak masuk ke riwayat commit.

---

## 4. Rencana Commit Milestone 0

1. `docs(plans): add m0 setup plan and configure gradle, manifest, keep rules`
2. `feat(theme): define TernakKu Material 3 color palette and typography`
