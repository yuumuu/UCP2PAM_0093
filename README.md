# TernakKu — Dokumentasi Proyek & Panduan Integrasi (UCP 2 PAM 2026)

Dokumentasi ini disiapkan untuk pengembangan aplikasi Android **TernakKu** (`D:/Dev/Android/TernakKu`) yang terintegrasi dengan RESTful API backend **ternak-be** (`D:/Dev/JavaScript/ternak-be`), mengacu pada **Ketentuan UCP 2 PAM 2026**, source code backend aktual, skema database MySQL (Sequelize), serta koleksi Postman resmi.

## Daftar Dokumen

| Dokumen | Deskripsi |
| --- | --- |
| [docs/API_CONTRACT.md](docs/API_CONTRACT.md) | Spesifikasi lengkap endpoint REST API, skema database MySQL, payload request/response, format error, autentikasi JWT, serta catatan perbedaan Postman vs implementasi aktual. |
| [docs/ANDROID_ARCHITECTURE_GUIDE.md](docs/ANDROID_ARCHITECTURE_GUIDE.md) | Panduan arsitektur Kotlin (**MVVM + Navigation Compose**), layer keamanan 2 lapis (**Authentication & Authorization**), implementasi **CRUDS**, penanganan error, dan setup Gradle/Manifest untuk proyek ini. |
| [docs/KETENTUAN_UCP2_CHECKLIST.md](docs/KETENTUAN_UCP2_CHECKLIST.md) | Rangkuman ketentuan UCP 2 PAM 2026, aturan repository & branch GitHub (`main` & `backend`), syarat dokumen prompting AI, jadwal/deadline, dan checklist presentasi. |

## Ringkasan Konfigurasi Lingkungan Saat Ini

### 1. Backend (`D:/Dev/JavaScript/ternak-be`)
- **Stack**: Node.js (`v22.22.3`), Express (`4.22.1`), Sequelize (`6.37.8`), MySQL (`mysql2`), JWT (`jsonwebtoken`), `bcrypt`, `express-validator`.
- **Database MySQL**:
  - Host: `localhost:3306`
  - Database: `ternak` (tabel `accounts` dan `hewans` otomatis dibuat oleh `sequelize.sync()`)
  - User: `root` (tanpa password sesuai `.env`)
- **Menjalankan Backend**:
  ```powershell
  cd D:\Dev\JavaScript\ternak-be
  npm run dev   # mode development (nodemon)
  # atau
  npm start     # mode standar (node src/index.js)
  ```
- **Cek Kesehatan Server**: buka `http://localhost:3000/health` (harus mengembalikan `"status": "UP"` dan `"database": "Connected"`).

### 2. Android App (`D:/Dev/Android/TernakKu`)
- **Package / Namespace**: `com.example.ternakku`
- **Konfigurasi Build Saat Ini**:
  - Android Gradle Plugin: `9.5.3`
  - Kotlin: `2.2.10`
  - Compose BOM: `2026.02.01`
  - `minSdk`: `26`, `compileSdk`: `37`, `targetSdk`: `37`
- **Base URL untuk Koneksi ke Backend Lokal**:
  - **Android Emulator**: `http://10.0.2.2:3000/`
  - **Perangkat Fisik (Wi-Fi / USB LAN yang sama)**: `http://<IP-Lokal-PC>:3000/`
  - Karena backend lokal berjalan di `http://` (bukan `https://`), pastikan `AndroidManifest.xml` mengaktifkan izin `INTERNET` dan `android:usesCleartextTraffic="true"` (atau konfigurasi `network_security_config.xml`).

## Referensi Eksternal (dari Ketentuan UCP 2)
- **Repository Backend**: `https://github.com/PascalPPshaa/ternak-be.git`
- **Dokumentasi Postman API**: `https://documenter.getpostman.com/view/41303003/2sBXqKnedr#e7f7849c-8e45-4b6d-ad8c-9aefb64638c1`
