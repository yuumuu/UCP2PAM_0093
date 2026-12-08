# TernakKU — RESTful Backend API

Backend RESTful API untuk ekosistem manajemen peternakan **TernakKU** (UCP 2 PAM 2026) yang dibangun menggunakan **Node.js**, **Express**, **Sequelize**, dan **MySQL**, dengan autentikasi & otorisasi berbasis **JSON Web Token (JWT)**.

> **Branch Repository (`UCP2PAM_0093`)**:
> - `backend` — Source code RESTful Backend API (branch ini)
> - `main` — Source code aplikasi mobile Android Kotlin (MVVM + Navigation Compose)

---

## Tech Stack

- **Runtime & Framework**: Node.js, Express (`^4.19.2`)
- **Database & ORM**: MySQL (`mysql2`), Sequelize (`^6.37.8`)
- **Keamanan & Autentikasi**: `jsonwebtoken`, `bcrypt`
- **Validasi & Konfigurasi**: `express-validator`, `dotenv`
- **Development**: `nodemon`

---

## Struktur Proyek

```text
src/
├── config/
│   └── database.js                # Konfigurasi koneksi Sequelize ke MySQL
├── controllers/
│   ├── auth.controller.js         # Handler register & login
│   └── hewan.controller.js        # Handler CRUD katalog hewan
├── middlewares/
│   ├── auth.middleware.js         # Verifikasi JWT Bearer token (401/403)
│   └── validate.middleware.js     # Handler error express-validator (400)
├── models/
│   ├── index.js                   # Inisialisasi model & sequelize.sync()
│   ├── Account.model.js           # Model tabel accounts (user credentials)
│   └── Hewan.model.js             # Model tabel hewans (katalog ternak)
├── routes/v1/
│   ├── index.js                   # Prefix /api/v1
│   ├── auth.routes.js             # Route /api/v1/auth/*
│   └── hewan.routes.js            # Route /api/v1/hewan/* (protected)
├── services/
│   ├── auth.service.js            # Logika register (bcrypt) & login (JWT)
│   └── hewan.service.js           # Logika transaksi CRUD tabel hewans
├── validations/
│   ├── auth.validation.js         # Validasi input register
│   └── hewan.validation.js        # Definisi rule validasi hewan
└── index.js                       # Entry point server & endpoint /health
```

---

## Cara Menjalankan di Lokal

### 1. Prasyarat
- Node.js & npm terpasang
- MySQL Server aktif (default port `3306`)

### 2. Instalasi Dependensi
```bash
npm install
```

### 3. Konfigurasi Environment
Salin `.env.example` menjadi `.env`, lalu sesuaikan nilainya:
```env
DB_NAME=ternak
DB_USER=root
DB_PASSWORD=
DB_HOST=localhost
DB_PORT=3306
PORT=3000
JWT_SECRET=your_jwt_secret_here
```

### 4. Siapkan Database MySQL
Buat database `ternak` di MySQL:
```sql
CREATE DATABASE IF NOT EXISTS ternak;
```
Tabel `accounts` dan `hewans` akan dibuat/disinkronisasi otomatis oleh `sequelize.sync()` saat server pertama kali dijalankan.

### 5. Jalankan Server
```bash
# Mode development (auto-reload dengan nodemon)
npm run dev

# Mode standar
npm start
```
Server berjalan di `http://localhost:3000` (untuk **Android Emulator**, akses melalui `http://10.0.2.2:3000`).

Verifikasi server & koneksi database melalui:
```http
GET http://localhost:3000/health
```

---

## Skema Database (Sequelize Models)

### Tabel `accounts` (`src/models/Account.model.js`)
| Kolom | Tipe | Keterangan |
| --- | --- | --- |
| `id` | `UUID` (`UUIDV4`) | Primary Key |
| `username` | `STRING` | Wajib, unik, min 3 karakter, tanpa spasi |
| `email` | `STRING` | Wajib, unik, format email valid |
| `password` | `STRING` | Wajib, min 8 karakter (tersimpan dalam hash `bcrypt`) |
| `createdAt` / `updatedAt` | `DATE` | Timestamp otomatis |

### Tabel `hewans` (`src/models/Hewan.model.js`)
| Kolom | Tipe | Keterangan |
| --- | --- | --- |
| `id` | `INTEGER` | Primary Key, `AUTO_INCREMENT` |
| `nama` | `STRING` | Wajib (nama hewan ternak) |
| `jenis` | `STRING` | Wajib (contoh: `Sapi`, `Kambing`) |
| `tanggal_lahir` | `DATEONLY` | Opsional (`YYYY-MM-DD`) |
| `harga` | `INTEGER` | Wajib (harga dalam Rupiah) |
| `status` | `ENUM('tersedia', 'terjual')` | Default `'tersedia'` |
| `createdAt` / `updatedAt` | `DATE` | Timestamp otomatis |

---

## Ringkasan Endpoint API

### Health Check
| Method | Endpoint | Auth | Deskripsi |
| --- | --- | --- | --- |
| `GET` | `/health` | Publik | Mengecek status server (`UP`/`DOWN`) dan koneksi database |

### Autentikasi (`/api/v1/auth`)
| Method | Endpoint | Auth | Body | Status Sukses |
| --- | --- | --- | --- | --- |
| `POST` | `/api/v1/auth/register` | Publik | `{ username, email, password }` | `201 Created` |
| `POST` | `/api/v1/auth/login` | Publik | `{ email, password }` | `200 OK` (mengembalikan `token` JWT berlaku `1d` dan `user`) |

### Katalog Hewan (`/api/v1/hewan`)
Semua endpoint `/api/v1/hewan` diproteksi oleh `authMiddleware` dan **wajib** menyertakan header:
```http
Authorization: Bearer <token>
```
Jika token tidak ada -> `401 Unauthorized`. Jika token tidak valid atau kadaluarsa -> `403 Forbidden`.

| Method | Endpoint | Deskripsi | Status Sukses |
| --- | --- | --- | --- |
| `GET` | `/api/v1/hewan` | Ambil seluruh data hewan (`createdAt DESC`) | `200 OK` |
| `GET` | `/api/v1/hewan/:id` | Ambil detail hewan berdasarkan ID | `200 OK` / `404` |
| `POST` | `/api/v1/hewan` | Tambah data hewan baru | `201 Created` |
| `PUT` | `/api/v1/hewan/:id` | Perbarui data hewan berdasarkan ID | `200 OK` |
| `DELETE` | `/api/v1/hewan/:id` | Hapus data hewan berdasarkan ID | `200 OK` |

---

## Referensi
- **Postman API Documentation**: [Collection of Ternak](https://documenter.getpostman.com/view/41303003/2sBXqKnedr#e7f7849c-8e45-4b6d-ad8c-9aefb64638c1)
- **Upstream Source**: `https://github.com/PascalPPshaa/ternak-be.git`
