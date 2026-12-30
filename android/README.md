# AgroAgent — Android Client (Kotlin)

[← Kembali ke Dokumentasi Utama Monorepo](../README.md)

Direktori `android/` berisi kode sumber aplikasi mobile **AgroAgent** yang dibangun menggunakan **Kotlin** untuk platform Android. Aplikasi ini menjadi antarmuka utama bagi petani greenhouse untuk memantau kondisi lingkungan secara *real-time*, mengelola perangkat IoT, mengontrol aktuator relay, serta berinteraksi dengan **AI Agent** melalui mekanisme persetujuan **Human-in-the-Loop**.

---

## 1. Tech Stack

- **Bahasa Pemrograman:** Kotlin
- **Platform & Build System:** Android SDK, Gradle (Kotlin DSL / Groovy), Android Studio
- **UI & Arsitektur:** Android Jetpack (ViewModel, Lifecycle, Navigation / Compose atau XML sesuai implementasi modul)
- **Networking:** REST API Client (JSON) terhubung ke [Backend FastAPI](../backend/README.md)
- **Keamanan Sesi:** Autentikasi berbasis JWT (*Bearer Token*)

---

## 2. Fitur Utama Modul Android

- **Autentikasi Pengguna (Auth):** Layar registrasi, login, dan penyimpanan sesi token JWT untuk mengakses endpoint backend secara aman.
- **Dashboard & Monitoring Sensor Real-Time:** Menampilkan pembacaan terbaru dan riwayat data lingkungan greenhouse (suhu udara, kelembapan udara, kelembapan tanah, dan intensitas cahaya).
- **Manajemen Perangkat IoT:** Mendaftarkan, memperbarui, mengelompokkan berdasarkan zona greenhouse, dan menghapus node perangkat ESP32 (sensor & modul relay).
- **Kontrol Aktuator Relay Manual:** Mengaktifkan atau mematikan aktuator (pompa air, kipas ventilasi, *mist maker*, lampu *grow light*) secara langsung melalui antarmuka aplikasi.
- **Asisten AI & Approval Gate (Human-in-the-Loop):**
  - Antarmuka percakapan bahasa alami dengan agen AI AgroAgent.
  - Menampilkan rencana aksi yang disusun agen AI sebelum eksekusi pada aktuator kritis.
  - Menyediakan tombol **Setujui (Approve)** atau **Tolak (Reject)** agar kontrol akhir tetap berada di tangan pengguna.

---

## 3. Cakupan Layer Aplikasi

Secara fungsional, kode Kotlin pada folder ini mengorganisasikan komponen aplikasi ke dalam beberapa lapisan utama:

- **UI / Presentation Layer:** Layar autentikasi, dashboard monitoring sensor, kontrol perangkat/relay, chat asisten AI, dan dialog konfirmasi *Human-in-the-Loop*.
- **Network / Data Layer:** Definisi endpoint REST API, *request/response DTO*, interceptor token JWT, serta repositori data ke backend FastAPI.
- **Session & Config Layer:** Pengelolaan `BASE_URL`, penyimpanan token sesi lokal, dan konfigurasi environment aplikasi.

---

## 4. Prasyarat (Prerequisites)

- **Android Studio** (versi stabil terbaru)
- **JDK 17** (sesuai konfigurasi Gradle / Android Studio)
- **Android SDK** beserta **Android Emulator** atau perangkat Android fisik (dengan *USB Debugging* aktif)
- Server **Backend FastAPI** yang sudah berjalan (lihat [backend/README.md](../backend/README.md))

---

## 5. Konfigurasi & Cara Menjalankan

1. **Buka Proyek:**
   Buka folder `android/` ini menggunakan **Android Studio**.
2. **Gradle Sync:**
   Tunggu hingga proses *Gradle Sync* dan pengunduhan *dependency* selesai.
3. **Konfigurasi `BASE_URL` Backend:**
   Sesuaikan alamat server backend pada berkas konfigurasi proyek (misalnya `BuildConfig` / `local.properties` / konstanta jaringan):
   - **Android Emulator:** `http://10.0.2.2:8000/`
   - **Perangkat Android Fisik (Jaringan Lokal):** `http://<IP-LOKAL-KOMPUTER>:8000/` (mis. `http://192.168.1.x:8000/`)
   - **Server Live / Staging:** `https://<domain-backend-anda>/`
4. **Jalankan Aplikasi:**
   - Pilih target Emulator atau perangkat fisik pada Android Studio.
   - Klik tombol **Run (`Shift + F10`)**, atau bangun APK melalui menu **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

---

## 6. Kredensial Pengujian Cepat

Untuk pengujian cepat (*smoke test*) setelah aplikasi berjalan dan terhubung ke backend, gunakan kredensial demo yang tercantum pada [README Utama](../README.md#8-demo-credentials).

---

## 7. Rilis APK Otomatis (GitHub Actions)

Repositori ini menggunakan workflow [`.github/workflows/release-android.yml`](../.github/workflows/release-android.yml) untuk mem-build dan mempublikasikan berkas APK siap pasang secara otomatis ke halaman **GitHub Releases**.

### Konfigurasi GitHub Secrets & Variables

Sebelum memicu rilis produksi, atur konfigurasi berikut pada **Settings → Secrets and variables → Actions** di repositori GitHub:

| Nama | Jenis | Wajib | Keterangan |
| :--- | :--- | :---: | :--- |
| `API_BASE_URL` | Secret / Variable | Disarankan | URL server backend produksi untuk `local.properties` (jika kosong, *fallback* ke `http://10.0.2.2:8000`). |
| `GOOGLE_SERVICES_JSON_BASE64` | Secret | Opsional | Isi berkas `app/google-services.json` dalam format Base64 (untuk Firebase / FCM). |
| `ANDROID_KEYSTORE_BASE64` | Secret | Disarankan | Berkas release keystore (`.jks` / `.keystore`) dalam format Base64. |
| `ANDROID_KEYSTORE_PASSWORD` | Secret | Disarankan | Password keystore. |
| `ANDROID_KEY_ALIAS` | Secret | Disarankan | Alias key di dalam keystore. |
| `ANDROID_KEY_PASSWORD` | Secret | Disarankan | Password key. |

> **Catatan:** Jika *secret* keystore belum diatur, workflow tetap menandatangani APK menggunakan keystore sementara (*self-signed*) agar APK tetap dapat langsung diunduh dan dipasang oleh pengguna. Untuk meng-encode berkas ke Base64 (Linux/macOS):
> ```bash
> base64 -w 0 release.keystore
> ```

### Cara Memicu Rilis

Workflow akan terpicu secara otomatis ketika tag Git baru dengan pola **`v<major>.<minor>.<patch>-fe`** (contoh: `v0.0.0-fe`, `v1.0.0-fe`) di-push ke repositori:

```bash
# Pastikan berada di branch/commit yang ingin dirilis
git checkout main
git pull origin main

# Buat dan push tag rilis Android
git tag v0.0.0-fe
git push origin v0.0.0-fe
```

### Hasil Rilis

Setelah workflow selesai, buka tab **Releases** di GitHub untuk mengunduh:
- `serakarsa-<tag>.apk` — berkas APK rilis yang sudah di-*zipalign* dan ditandatangani.
- `serakarsa-<tag>.apk.sha256` — checksum SHA-256 untuk verifikasi integritas berkas.
