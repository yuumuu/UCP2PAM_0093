# Milestone 3 — Presentation Layer (`UiState` & `ViewModel`)

**Tanggal Rencana:** 6 Desember 2026  
**Target:** Menyediakan pengelolaan *state* reaktif berbasis `StateFlow` dan `SharedFlow` untuk autentikasi pengguna serta manajemen **CRUDS** (*Create, Read, Update, Delete, Search*) katalog hewan ternak.

---

## 1. Kontrak State UI (`UiState.kt`)

- `UiState<out T>`: `Idle`, `Loading`, `Success(data)`, dan `Error(message)` untuk merepresentasikan setiap siklus pemanggilan API secara konsisten.
- `StatusFilter`: `SEMUA`, `TERSEDIA`, dan `TERJUAL` untuk filter cepat pada daftar katalog.

---

## 2. `AuthViewModel`

- Mengamati `AuthRepository.sessionState` melalui `StateFlow<SessionState>` (`Loading` / `Unauthenticated` / `Authenticated`) sehingga `TernakNavGraph` mengetahui status login tanpa layar berkedip.
- Memvalidasi form **Login** dan **Register** di sisi *client* sebelum memanggil API (`Validators`).
- Mengirim *one-shot event* (`AuthEvent.LoginSuccess`, `AuthEvent.RegisterSuccess`) agar navigasi terjadi tepat sekali tanpa terpicu ulang saat rotasi layar.
- Menyediakan fungsi `setLoginInfoMessage()` saat pengguna diarahkan otomatis karena error `401`/`403` dan `logout()` untuk menghapus sesi.

---

## 3. `HewanViewModel` (CRUDS + Client-Side Search)

- **Read & Refresh**: `loadHewanList(isRefresh)` mengambil seluruh data dari `GET /api/v1/hewan` dan menyimpan ringkasan statistik (`total`, `tersedia`, `terjual`).
- **Search & Filter (Client-Side)**: Menggabungkan `listUiState`, `searchQuery`, dan `statusFilter` memakai operator `combine` untuk menyaring daftar berdasarkan `nama` maupun `jenis` (*case-insensitive*) secara *real-time*.
- **Detail, Create, Update, Delete**:
  - `loadHewanDetail(id)` mengambil detail dari `GET /api/v1/hewan/:id`.
  - `prepareCreateForm()` dan `prepareEditForm(id)` menyiapkan state form Tambah/Edit beserta validasi sebelum `POST`/`PUT`.
  - Setelah `createHewan`, `updateHewan`, atau `deleteHewan` berhasil, `loadHewanList()` otomatis dipanggil ulang agar daftar di aplikasi selalu sinkron dengan MySQL.

---

## 4. Rencana Commit Milestone 3

1. `feat(viewmodel): add UiState, AuthViewModel, and m3 plan`
2. `feat(viewmodel): add HewanViewModel with CRUDS and client-side search/filter`
