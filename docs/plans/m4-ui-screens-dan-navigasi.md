# Milestone 4 — Komponen UI, Layar Jetpack Compose & Navigasi

**Tanggal Rencana:** 7–8 Desember 2026  
**Target:** Membangun antarmuka pengguna Material 3 lengkap beserta alur navigasi terproteksi **Navigation Compose**.

---

## 1. Komponen Reusable (`ui/components/`)

- **`StatusBadge.kt`**: Badge pil semantik untuk status `"tersedia"` (hijau) dan `"terjual"` (kuning hangat/amber) agar kondisi stok langsung terbaca.
- **`HewanCard.kt`**: Kartu daftar ternak dengan ikon jenis, nama ternak, jenis, tanggal lahir + usia singkat, harga Rupiah tebal, dan `StatusBadge`.
- **`CommonFeedback.kt`**: `ErrorBanner`, `InfoBanner` (berbagi komponen banner internal), `LoadingContent`, `EmptyStateView`, dan `ConfirmDialog` untuk konfirmasi hapus atau logout.

---

## 2. Daftar Layar (`ui/screens/`)

1. **`LoginScreen.kt` & `RegisterScreen.kt`**:
   - Form autentikasi dengan validasi *inline*, *toggle* visibilitas password, loading indicator pada tombol aksi, dan tampilan error/info yang jelas.
2. **`HewanListScreen.kt`**:
   - `TopAppBar` menampilkan identitas pengguna (`username`) dan tombol Refresh & Logout (beserta konfirmasi dialog).
   - Strip ringkasan statistik (`Total`, `Tersedia`, `Terjual`).
   - Kolom pencarian *real-time* + `FilterChip` status (`Semua`, `Tersedia`, `Terjual`).
   - `PullToRefreshBox` + `LazyColumn` berisi `HewanCard` serta `ExtendedFloatingActionButton` untuk tambah ternak.
3. **`HewanDetailScreen.kt`**:
   - Kartu ringkasan harga & status, detail lengkap ternak (ID, jenis, tanggal lahir + usia, `createdAt`, `updatedAt`), serta tombol **Edit** dan **Hapus** dengan `ConfirmDialog`.
4. **`HewanFormScreen.kt`**:
   - Mendukung mode **Tambah** (`hewanId == null`) dan **Edit** (`hewanId != null`).
   - *Quick-pick chips* jenis ternak (`Sapi`, `Kambing`, `Domba`, `Kerbau`, `Ayam`), pemilih tanggal Material 3 `DatePickerDialog` (konversi UTC aman terhadap zona waktu WIB), pratinjau format Rupiah saat mengetik harga, dan pemilih status.

---

## 3. Alur Navigasi & Proteksi Sesi (`ui/navigation/`)

```text
[Start] --> cek AuthViewModel.sessionState
   ├── (Loading)          ──> Splash loading screen (mencegah flicker)
   ├── (Unauthenticated)  ──> LoginScreen <──> RegisterScreen
   └── (Authenticated)    ──> HewanListScreen
                                 ├── Tap Item ──> HewanDetailScreen(id) ──> Edit/Delete
                                 ├── FAB (+)  ──> HewanFormScreen(null)
                                 └── Logout / 401 / 403 ──> clear backstack ──> LoginScreen
```

---

## 4. Rencana Commit Milestone 4

1. `feat(ui): create reusable StatusBadge, HewanCard, feedback components, and m4 plan`
2. `feat(ui): implement LoginScreen and RegisterScreen`
3. `feat(ui): implement HewanListScreen with real-time search, filter, and pull-to-refresh`
4. `feat(ui): implement HewanDetailScreen with delete confirmation dialog`
5. `feat(ui): implement HewanFormScreen for create and edit with DatePickerDialog`
6. `feat(nav): wire TernakNavGraph and MainActivity with session protection`
