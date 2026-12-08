# Milestone 2 — Keamanan 2 Lapis, Networking, Repository & DI

**Tanggal Rencana:** 5–6 Desember 2026  
**Target:** Mengimplementasikan *Authentication & Authorization* (JWT + DataStore + OkHttp `AuthInterceptor`), layanan Retrofit untuk seluruh endpoint `ternak-be`, layer `Repository` berbasis `Result<T>`, dan *Dependency Injection* manual (`AppContainer`).

---

## 1. Desain Keamanan 2 Lapis

1. **Authentication Layer (`AuthRepository` + `TokenManager`)**:
   - Login/Register lewat `/api/v1/auth/login` dan `/api/v1/auth/register`.
   - Token JWT, `userId`, dan `username` disimpan secara persisten di perangkat memakai **Preferences DataStore** (`ternakku_session`), dilengkapi *in-memory cache* (`@Volatile`) agar dapat dibaca sinkron oleh interceptor OkHttp.
2. **Authorization Layer (`AuthInterceptor` + `SessionManager`)**:
   - Endpoint publik (`/api/v1/auth/**`, `/health`) dilewatkan tanpa header `Authorization` dan kegagalan `401` pada Login (misal *"Password salah"*) tidak dianggap sesi kadaluarsa.
   - Seluruh endpoint terproteksi (`/api/v1/hewan/**`) otomatis disisipi header `Authorization: Bearer <token>`.
   - Jika server mengembalikan `401` atau `403`, sesi di `TokenManager` langsung dibersihkan dan `SessionManager` memancarkan event ke UI/NavGraph untuk membersihkan *backstack* dan mengarahkan pengguna kembali ke `LoginScreen`.

---

## 2. Kontrak Endpoint Retrofit

- **`AuthApiService`**: `POST api/v1/auth/login`, `POST api/v1/auth/register`.
- **`HewanApiService`**: `GET api/v1/hewan` (Read All), `GET api/v1/hewan/{id}` (Read One), `POST api/v1/hewan` (Create), `PUT api/v1/hewan/{id}` (Update), `DELETE api/v1/hewan/{id}` (Delete).
- **`ApiClient`**: `OkHttpClient` dengan timeout 15 detik + `HttpLoggingInterceptor` aktif khusus di `BuildConfig.DEBUG`, mengarah ke `BuildConfig.BASE_URL` (`http://10.0.2.2:3000/`).

---

## 3. Repository & Dependency Injection

- **`AuthRepository` & `HewanRepository`**: Dibuat dalam bentuk *interface + implementation* dengan pembungkus `Result<T>` agar ViewModel mudah diuji secara terisolasi memakai *fake repository*.
- **`AppContainer` & `TernakKuApplication`**: Menyediakan instance *singleton* seluruh layer data selama siklus hidup aplikasi.

---

## 4. Rencana Commit Milestone 2

1. `feat(security): implement TokenManager with DataStore, SessionManager, and m2 plan`
2. `feat(network): add Retrofit API services, AuthInterceptor, and ApiClient`
3. `feat(data): implement AuthRepository and HewanRepository with Result mapping`
4. `feat(di): add AppContainer and TernakKuApplication setup`
