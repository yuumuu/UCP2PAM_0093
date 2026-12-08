# Kontrak RESTful API & Skema Database — TernakKu

Dokumen ini disusun berdasarkan verifikasi langsung terhadap source code backend di `D:/Dev/JavaScript/ternak-be/src/` dan koleksi Postman resmi (`COLLECTION OF TERNAK`).

---

## 1. Informasi Dasar API

| Item | Nilai |
| --- | --- |
| **Base URL (Backend Lokal)** | `http://localhost:3000` |
| **Base URL (Android Emulator)** | `http://10.0.2.2:3000` |
| **API Prefix** | `/api/v1` |
| **Content-Type** | `application/json` |
| **Skema Autentikasi** | `Authorization: Bearer <token>` (JWT, `expiresIn: 1d`) |

---

## 2. Skema Database MySQL (Model Sequelize)

Database `ternak` memiliki 2 tabel utama yang didefinisikan oleh Sequelize (`sequelize.sync()`):

### A. Tabel `accounts` (Model: `Account`)
Sumber: `src/models/Account.model.js`

| Kolom | Tipe MySQL | Constraint | Keterangan |
| --- | --- | --- | --- |
| `id` | `CHAR(36)` (UUID v4) | Primary Key, Auto-generated | ID unik pengguna |
| `username` | `VARCHAR(255)` | `NOT NULL`, `UNIQUE` | Username (min 3 karakter, tanpa spasi) |
| `password` | `VARCHAR(255)` | `NOT NULL` | Password ter-hash (`bcrypt`, salt 10) |
| `email` | `VARCHAR(255)` | `NOT NULL`, `UNIQUE` | Email pengguna |
| `createdAt` | `DATETIME` | `NOT NULL` | Timestamp pembuatan |
| `updatedAt` | `DATETIME` | `NOT NULL` | Timestamp pembaruan |

### B. Tabel `hewans` (Model: `Hewan`)
Sumber: `src/models/Hewan.model.js`

| Kolom | Tipe MySQL | Constraint | Keterangan |
| --- | --- | --- | --- |
| `id` | `INT` | Primary Key, `AUTO_INCREMENT` | ID katalog hewan |
| `nama` | `VARCHAR(255)` | `NOT NULL` | Nama hewan ternak (contoh: `"Kambing Anubis"`) |
| `jenis` | `VARCHAR(255)` | `NOT NULL` | Jenis hewan (contoh: `"Sapi"`, `"Kambing"`) |
| `tanggal_lahir` | `DATE` (`DATEONLY`) | Nullable (`NULL`) | Format `YYYY-MM-DD` (contoh: `"2023-05-20"`) |
| `harga` | `INT` | `NOT NULL` | Harga dalam integer Rupiah (contoh: `25000000`) |
| `status` | `ENUM('tersedia', 'terjual')` | Default `'tersedia'` | Status ketersediaan hewan |
| `createdAt` | `DATETIME` | `NOT NULL` | Timestamp pembuatan |
| `updatedAt` | `DATETIME` | `NOT NULL` | Timestamp pembaruan |

---

## 3. Endpoint Health Check (Publik)

### `GET /health`
Memeriksa status server Express dan koneksi MySQL.

- **Response `200 OK`**:
```json
{
  "status": "UP",
  "message": "Server and Database are running smoothly",
  "timestamp": "2026-12-08T01:27:10.896Z",
  "database": "Connected"
}
```
- **Response `503 Service Unavailable`** (jika MySQL mati):
```json
{
  "status": "DOWN",
  "message": "Database connection failed",
  "timestamp": "2026-12-08T01:27:10.896Z",
  "error": "..."
}
```

---

## 4. Endpoint Autentikasi (`/api/v1/auth`)

### 4.1 Register Pengguna
`POST /api/v1/auth/register` (Tanpa token)

#### Validasi Request (`src/validations/auth.validation.js`):
- `username`: wajib diisi, di-`trim()`, minimal **3 karakter**, **tidak boleh mengandung spasi**.
- `email`: harus format email valid, otomatis di-`normalizeEmail()`.
- `password`: minimal **8 karakter**.

#### Request Body:
```json
{
  "username": "ab.raaa",
  "email": "abrayudhistira59@gmail.com",
  "password": "password123"
}
```

#### Response `201 Created`:
```json
{
  "message": "Registrasi Berhasil",
  "data": {
    "id": "2e823099-1f40-42e0-854d-23a4c85af295",
    "username": "ab.raaa",
    "email": "abrayudhistira59@gmail.com",
    "updatedAt": "2026-04-30T17:07:12.013Z",
    "createdAt": "2026-04-30T17:07:12.013Z"
  }
}
```

#### Response `400 Bad Request` (ada 2 bentuk format error!):
1. **Error validasi input (`express-validator`)**:
```json
{
  "success": false,
  "errors": [
    {
      "type": "field",
      "value": "ab",
      "msg": "Username minimal 3 karakter",
      "path": "username",
      "location": "body"
    }
  ]
}
```
2. **Error duplikasi akun (`AuthService`)**:
```json
{
  "message": "Email sudah digunakan"
}
```
atau
```json
{
  "message": "Username sudah digunakan"
}
```

---

### 4.2 Login Pengguna
`POST /api/v1/auth/login` (Tanpa token)

#### Request Body:
```json
{
  "email": "abrayudhistira59@gmail.com",
  "password": "password123"
}
```

#### Response `200 OK`:
```json
{
  "message": "Login Berhasil",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": "fce56ada-08c6-4f56-a81b-922c23b365dc",
    "username": "ab.raaa"
  }
}
```
> **Catatan JWT**: Token ditandatangani dengan payload `{ id, username }` dan masa berlaku `1d` (24 jam).

#### Response `401 Unauthorized`:
```json
{
  "message": "User tidak ditemukan"
}
```
atau
```json
{
  "message": "Password salah"
}
```

---

## 5. Endpoint Manajemen Katalog Hewan (`/api/v1/hewan`)

> **Proteksi Middleware (`authMiddleware`)**: Semua endpoint di bawah wajib menyertakan header:
> `Authorization: Bearer <jwt_token>`

### Respon Error Autentikasi/Otorisasi Middleware (berlaku untuk semua endpoint `/hewan`):
- **`401 Unauthorized`** (Header `Authorization` tidak ada atau tidak diawali `"Bearer "`):
  ```json
  { "message": "Akses ditolak, token tidak ada" }
  ```
- **`403 Forbidden`** (Token invalid, dimodifikasi, atau kadaluarsa):
  ```json
  { "message": "Token tidak valid atau kadaluarsa" }
  ```

---

### 5.1 Ambil Semua Data Hewan (Read All)
`GET /api/v1/hewan`

Data diurutkan berdasarkan `createdAt DESC` (terbaru di atas).

#### Response `200 OK`:
```json
{
  "success": true,
  "message": "Data berhasil diambil!",
  "data": [
    {
      "id": 3,
      "nama": "Kambing Anubis",
      "jenis": "Kambing",
      "tanggal_lahir": "2023-05-20",
      "harga": 45000000,
      "status": "tersedia",
      "createdAt": "2026-04-30T16:52:05.000Z",
      "updatedAt": "2026-04-30T16:52:05.000Z"
    }
  ]
}
```

#### Response `500 Internal Server Error`:
```json
{
  "success": false,
  "message": "..."
}
```

---

### 5.2 Ambil Detail Hewan Berdasarkan ID (Read One)
`GET /api/v1/hewan/:id`

#### Response `200 OK`:
```json
{
  "success": true,
  "message": "Data berhasil diambil!",
  "data": {
    "id": 1,
    "nama": "Sapi Limousinku",
    "jenis": "Sapi",
    "tanggal_lahir": "2023-05-20",
    "harga": 25000000,
    "status": "tersedia",
    "createdAt": "2026-04-30T16:43:55.000Z",
    "updatedAt": "2026-04-30T16:47:04.000Z"
  }
}
```

#### Response `404 Not Found`:
```json
{
  "success": false,
  "message": "Hewan tidak ditemukan"
}
```

---

### 5.3 Tambah Data Hewan (Create)
`POST /api/v1/hewan`

#### Request Body:
```json
{
  "nama": "Kambing Anubis",
  "jenis": "Kambing",
  "tanggal_lahir": "2023-05-20",
  "harga": 45000000,
  "status": "tersedia"
}
```
- `nama` (`String`, wajib)
- `jenis` (`String`, wajib)
- `tanggal_lahir` (`String` format `"YYYY-MM-DD"`, opsional/nullable)
- `harga` (`Int`, wajib)
- `status` (`"tersedia"` | `"terjual"`, opsional, default `"tersedia"`)

#### Response `201 Created`:
```json
{
  "success": true,
  "message": "Data berhasil ditambahkan!",
  "data": {
    "id": 3,
    "nama": "Kambing Anubis",
    "jenis": "Kambing",
    "tanggal_lahir": "2023-05-20",
    "harga": 45000000,
    "status": "tersedia",
    "updatedAt": "2026-04-30T16:52:05.889Z",
    "createdAt": "2026-04-30T16:52:05.889Z"
  }
}
```

#### Response `400 Bad Request`:
```json
{
  "success": false,
  "message": "..."
}
```

---

### 5.4 Perbarui Data Hewan (Update)
`PUT /api/v1/hewan/:id`

Mendukung update seluruh field maupun sebagian field (*partial update*).

#### Request Body:
```json
{
  "nama": "Sapi Limo1234",
  "jenis": "Sapi",
  "tanggal_lahir": "2023-05-20",
  "harga": 25000000,
  "status": "terjual"
}
```

#### Response `200 OK`:
```json
{
  "success": true,
  "message": "Update berhasil",
  "data": {
    "id": 1,
    "nama": "Sapi Limo1234",
    "jenis": "Sapi",
    "tanggal_lahir": "2023-05-20",
    "harga": 25000000,
    "status": "terjual",
    "createdAt": "2026-04-30T16:43:55.000Z",
    "updatedAt": "2026-04-30T16:47:04.400Z"
  }
}
```

#### Response `400 Bad Request` (termasuk jika ID tidak ditemukan):
```json
{
  "success": false,
  "message": "Hewan tidak ditemukan"
}
```

---

### 5.5 Hapus Data Hewan (Delete)
`DELETE /api/v1/hewan/:id`

#### Response `200 OK`:
```json
{
  "success": true,
  "message": "Data hewan berhasil dihapus"
}
```

#### Response `400 Bad Request` (termasuk jika ID tidak ditemukan):
```json
{
  "success": false,
  "message": "Hewan tidak ditemukan"
}
```

---

## 6. Catatan Penting Perbedaan Kode Aktual vs Dokumentasi Postman

Saat mengimplementasikan client Android, perhatikan temuan berikut dari source code `ternak-be`:

1. **Endpoint `GET ALL` di Postman**: Contoh URL pada item `HEWAN GET ALL REQUEST` di Postman tertulis `/api/v1/hewan/1`, padahal yang benar untuk mengambil semua data adalah **`GET /api/v1/hewan`** (tanpa ID).
2. **Fitur Search (CRUDS)**: Backend `GET /api/v1/hewan` belum memiliki query parameter `?search=` atau filter server-side. Oleh karena itu, fitur **Search** pada aplikasi Android diimplementasikan di sisi client (memfilter list berdasarkan `nama`, `jenis`, atau `status` di `ViewModel`).
3. **Middleware Validasi Hewan**: File `src/validations/hewan.validation.js` ada di repository backend, namun belum dipasang pada `src/routes/v1/hewan.routes.js`. Oleh karena itu, aplikasi Android **wajib melakukan validasi input di sisi UI/ViewModel** sebelum mengirim `POST`/`PUT` (misal: `nama` & `jenis` tidak kosong, `harga > 0`, format `tanggal_lahir` `YYYY-MM-DD`, dan `status` hanya `"tersedia"` atau `"terjual"`).
4. **Dua Bentuk Payload Error**:
   - Endpoint `/auth/register` (jika gagal validasi `express-validator`) mengembalikan `{ "success": false, "errors": [ { "msg": "...", "path": "..." } ] }`.
   - Endpoint lain dan middleware JWT mengembalikan `{ "message": "..." }` atau `{ "success": false, "message": "..." }`.
   - Parser error di Android (`ErrorResponseParser`) harus menangani kedua bentuk JSON tersebut.
5. **Aturan Username**: Pada contoh `LOGIN RESPONSE` di Postman terlihat username mengandung spasi (`"Abra Yudhistira Rachmadi"`), namun aturan `auth.validation.js` saat ini **melarang spasi pada username** saat register (`"Username tidak boleh mengandung spasi"`).
