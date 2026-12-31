# Serakarsa Greenhouse Automation

**Solusi Otomasi & Kontrol IoT Greenhouse Berbasis AI Agent (Human-in-the-Loop)**

---

## 1. Overview

**AgroAgent** adalah sistem otomasi cerdas untuk lingkungan petani greenhouse yang menggabungkan perangkat IoT berbasis **ESP32 (C++)** (sensor & aktuator relay), antarmuka aplikasi **Android (Kotlin)**, serta backend dan agen AI berbasis **FastAPI (Python)**, **LangChain**, dan **DeepSeek-V4.1-Flash-1214**.

Tidak sekadar chatbot teks, agen AI pada AgroAgent mampu membaca telemetri sensor secara *real-time*, memecah instruksi kompleks menjadi langkah eksekusi (*task decomposition*), memanggil fungsi kontrol perangkat (*tool calling*), serta menerapkan gerbang persetujuan manusia (*Human-in-the-Loop*) sebelum menjalankan aksi kritis pada aktuator.

### Struktur Monorepo

Repositori ini menggunakan pendekatan **monorepo** yang memisahkan pengembangan ke dalam tiga direktori utama:

```text
.
├── android/          # Aplikasi mobile Android (Kotlin)
│   └── README.md
├── backend/          # REST API & AI Agent Orchestration (Python FastAPI)
│   └── README.md
├── hardware/         # Firmware IoT mikrokontroler ESP32 (C++)
│   └── README.md
└── README.md         # Dokumentasi utama monorepo
```

| Direktori | Stack Utama | Peran dalam Sistem | Dokumentasi Detail |
| :--- | :--- | :--- | :--- |
| [`android/`](./android) | Kotlin, Android SDK, Gradle | Antarmuka pengguna (Auth, monitoring sensor, kontrol relay manual, chat AI Agent, dan dialog *Human-in-the-Loop*). | [android/README.md](./android/README.md) |
| [`backend/`](./backend) | Python, FastAPI, LangChain, DeepSeek | Server REST API, autentikasi JWT, manajemen perangkat & telemetri sensor, serta orkestrasi AI Agent (*tool calling*). | [backend/README.md](./backend/README.md) |
| [`hardware/`](./hardware) | C++, ESP32 (Arduino / PlatformIO) | Firmware ESP32 untuk pembacaan sensor lingkungan greenhouse dan eksekusi kontrol aktuator relay. | [hardware/README.md](./hardware/README.md) |

---

## 2. Key Features

- **Autentikasi & Otorisasi Pengguna (Auth):** Sistem registrasi, login, dan proteksi sesi berbasis token (JWT) untuk menjaga keamanan akses perangkat greenhouse.
- **Manajemen Perangkat IoT:** Pendaftaran, pembaruan status, pengelompokan, dan penghapusan node perangkat IoT (sensor & modul relay) pada masing-masing zona greenhouse.
- **Monitoring Sensor Real-Time:** Pemantauan data lingkungan greenhouse (suhu udara, kelembapan udara, kelembapan tanah, dan intensitas cahaya) beserta riwayat pembacaan untuk analisis kondisi tanaman.
- **Kontrol Aktuator Relay:** Pengendalian aktuator (pompa air, kipas ventilasi, *mist maker*, lampu *grow light*, dll.) baik secara manual melalui aplikasi maupun melalui agen AI.
- **AI Agent Orchestration (Tool Calling):** Agen AI berbasis LangChain + DeepSeek-V4.1-Flash-1214 yang menerjemahkan perintah bahasa alami petani menjadi pemanggilan API/alat (*tool calling*) untuk mengecek sensor dan menyusun rencana aksi.
- **Human-in-the-Loop (Approval Gate):** Sebelum agen AI mengeksekusi perubahan kritis pada aktuator relay (misalnya menyalakan/mematikan pompa atau kipas dalam durasi tertentu), sistem menampilkan permintaan konfirmasi kepada pengguna untuk disetujui atau ditolak.

---

## 3. Tech Stack

### Mobile Client (`android/`)
- **Bahasa:** Kotlin
- **Platform:** Android Studio / Gradle (`minSDK` disesuaikan pada konfigurasi proyek)
- **Komunikasi API:** REST API (JSON) dengan autentikasi JWT

### Backend & AI Agent (`backend/`)
- **Framework Backend:** Python + FastAPI
- **Database:** PostgreSQL
- **AI Orchestration:** LangChain
- **LLM Engine:** DeepSeek-V4.1-Flash-1214
- **Server ASGI:** Uvicorn
- **Data Validation:** Pydantic

### Hardware / IoT Firmware (`hardware/`)
- **Bahasa:** C++
- **Mikrokontroler:** ESP32
- **Framework / Build Tool:** Arduino Framework / PlatformIO
- **Perangkat Keras:** Sensor lingkungan (suhu, kelembapan udara, kelembapan tanah, intensitas cahaya) dan modul aktuator relay

---

## 4. System Prerequisites

Pastikan perangkat Anda telah terpasang komponen berikut sebelum menjalankan proyek secara lokal:

- **Python** versi 3.10 atau lebih baru beserta **pip** (Python Package Manager)
- **PostgreSQL** versi 14 atau lebih baru sebagai database utama
- **Android Studio** (versi stabil terbaru) dengan Android SDK & Emulator / perangkat Android fisik
- **JDK** versi 17 (sesuai konfigurasi Gradle / Android Studio)
- **PlatformIO** (ekstensi VS Code) atau **Arduino IDE** dengan paket board **ESP32** (untuk kompilasi & *flashing* firmware C++)
- **Git** untuk kloning repositori
- **API Key** aktif untuk mengakses model **DeepSeek-V4.1-Flash-1214**

---

## 5. Environment Variables

Buat berkas `.env` pada direktori backend (`backend/.env`) berdasarkan konfigurasi berikut. Jangan pernah mengunggah berkas `.env` asli ke repositori publik.

```env
# Konfigurasi Aplikasi
APP_NAME=AgroAgent Greenhouse API
APP_ENV=development
APP_HOST=0.0.0.0
APP_PORT=8000

# Keamanan / Autentikasi (JWT)
SECRET_KEY=ganti_dengan_secret_key_acak_yang_kuat
ALGORITHM=HS256
ACCESS_TOKEN_EXPIRE_MINUTES=60

# Konfigurasi Database (PostgreSQL)
DATABASE_URL=postgresql://postgres:password@localhost:5432/agroagent

# Konfigurasi LLM (DeepSeek via LangChain)
DEEPSEEK_API_KEY=masukkan_api_key_deepseek_anda
DEEPSEEK_MODEL=DeepSeek-V4.1-Flash-1214
DEEPSEEK_BASE_URL=https://api.deepseek.com/v1

# Konfigurasi IoT / Hardware (Opsional sesuai protokol)
IOT_API_KEY=kunci_otentikasi_perangkat_iot
```

---

## 6. Getting Started

Clone repositori terlebih dahulu:

```bash
git clone https://github.com/USERNAME/NAMA-REPOSITORI.git
cd NAMA-REPOSITORI
```

### A. Menjalankan Backend (`backend/` — Python FastAPI + LangChain)

Lihat panduan lengkap di [backend/README.md](./backend/README.md).

1. Masuk ke direktori backend:
   ```bash
   cd backend
   ```
2. Buat dan aktifkan *virtual environment*:
   ```bash
   python -m venv venv
   # Linux/macOS
   source venv/bin/activate
   # Windows
   venv\Scripts\activate
   ```
3. Pasang seluruh *dependency*:
   ```bash
   pip install -r requirements.txt
   ```
4. Pastikan database PostgreSQL (mis. `agroagent`) telah dibuat, lalu siapkan berkas `.env` dari template dan isi `DATABASE_URL`, `DEEPSEEK_API_KEY`, serta `SECRET_KEY`:
   ```bash
   cp .env.example .env
   ```
5. Jalankan server FastAPI:
   ```bash
   uvicorn main:app --reload --host 0.0.0.0 --port 8000
   ```
6. Setelah berjalan, dokumentasi interaktif Swagger UI dapat diakses melalui `http://localhost:8000/docs`.

### B. Menjalankan Aplikasi Android (`android/` — Kotlin)

Lihat panduan lengkap di [android/README.md](./android/README.md).

1. Buka folder `android/` menggunakan **Android Studio**.
2. Tunggu proses **Gradle Sync** selesai.
3. Sesuaikan `BASE_URL` backend pada berkas konfigurasi aplikasi Android:
   - Gunakan `http://10.0.2.2:8000/` jika menjalankan di **Android Emulator**.
   - Gunakan alamat IP lokal komputer (mis. `http://192.168.1.x:8000/`) atau URL *live deployment* jika menguji di **perangkat fisik**.
4. Klik **Run** pada Android Studio atau pasang berkas APK dari halaman GitHub Releases.

### C. Menjalankan Firmware Hardware (`hardware/` — C++ ESP32)

Lihat panduan lengkap di [hardware/README.md](./hardware/README.md).

1. Buka folder `hardware/` menggunakan **PlatformIO (VS Code)** atau **Arduino IDE**.
2. Konfigurasikan kredensial Wi-Fi, URL endpoint backend FastAPI, `IOT_API_KEY`, dan pemetaan pin GPIO sensor/relay.
3. Hubungkan board **ESP32** ke komputer melalui kabel USB, lalu lakukan **Build & Upload (Flash)**.
4. Buka **Serial Monitor** (baud rate `115200`) untuk memverifikasi koneksi Wi-Fi, pengiriman data sensor, dan penerimaan perintah relay.

---

## 7. Usage Example

Berikut contoh alur penggunaan utama (*end-to-end*) pada sistem AgroAgent:

1. **Login ke Aplikasi:** Masuk menggunakan akun demo atau buat akun baru pada menu **Auth**.
2. **Cek Perangkat & Sensor:** Buka menu **Manajemen Perangkat** dan **Monitoring Sensor** untuk memastikan node sensor dan relay ESP32 berstatus aktif.
3. **Interaksi dengan Agen AI:** Ketik atau kirim instruksi alami pada layar asisten, misalnya:
   > *"Tolong cek suhu dan kelembapan tanah di Greenhouse A. Jika tanah terlalu kering, nyalakan pompa irigasi selama 10 menit."*
4. **Eksekusi Agen (Tool Calling & Reasoning):**
   - Agen AI memanggil *tool* pembacaan sensor untuk mengambil data terbaru dari backend.
   - Agen menganalisis kondisi dan menyusun rekomendasi aksi (misalnya: *Aktifkan Relay Pompa A selama 10 menit*).
5. **Persetujuan Manusia (Human-in-the-Loop):**
   - Aplikasi menampilkan dialog konfirmasi tindakan kritis.
   - Pengguna menekan **Setujui (Approve)** agar perintah dikirim ke aktuator relay ESP32, atau **Tolak (Reject)** untuk membatalkan aksi.
6. **Verifikasi Status:** Status aktuator relay dan log eksekusi diperbarui secara *real-time* di dashboard aplikasi.

---

## 8. Demo Credentials

Gunakan kredensial akun demo berikut untuk keperluan pengujian (*smoke test*) oleh dewan juri tanpa perlu registrasi baru:

| Peran | Email / Username | Password |
| :--- | :--- | :--- |
| Demo Petani / User | `demo.petani@example.com` | `AgroDemo2026!` |

> **Catatan:** Data yang digunakan pada akun demo bersifat sintetis/dummy sesuai ketentuan kompetisi. Ganti kredensial ini dengan akun demo aktif yang telah Anda siapkan sebelum batas waktu pengumpulan.

---

## 9. Release & CI/CD (GitHub Actions)

Repositori ini menyediakan workflow rilis otomatis yang dipicu melalui push tag Git terpisah untuk aplikasi Android dan container Backend:

| Komponen | Pola Tag | Contoh Tag | Target Rilis | Dokumentasi Detail |
| :--- | :--- | :--- | :--- | :--- |
| Android APK (`android/`) | `v*.*.*-fe` | `v0.0.0-fe` | **GitHub Releases** (`serakarsa-<tag>.apk`) | [android/README.md](./android/README.md#7-rilis-apk-otomatis-github-actions) |
| Backend Container (`backend/`) | `v*.*.*-be` | `v0.0.0-be` | **GitHub Container Registry** (`ghcr.io/<owner>/<repo>/backend`) | [backend/README.md](./backend/README.md#8-docker--rilis-container-otomatis-github-actions) |

```bash
# Memicu rilis APK Android
git tag v0.0.0-fe && git push origin v0.0.0-fe

# Memicu rilis container Backend
git tag v0.0.0-be && git push origin v0.0.0-be
```

---

## 10. License & Acknowledgments

### Lisensi
Proyek ini dilisensikan di bawah **MIT License**. Silakan lihat berkas `LICENSE` untuk detail lengkap penggunaan dan distribusi ulang.

### Ucapan Terima Kasih & Atribusi
- **Tech League 2026** — Diselenggarakan oleh **Google Developer Group on Campus IPB University**.
- Ekosistem *open-source* yang mendukung proyek ini: **Kotlin**, **Android Jetpack**, **FastAPI**, **LangChain**, **ESP32 / Arduino-ESP32**, dan model **DeepSeek-V4.1-Flash-1214**.
- **Deklarasi Alat Bantu AI:** Selama proses pengembangan, tim memanfaatkan alat bantu AI (seperti Claude Code) untuk membantu penulisan kode, *debugging*, *refactoring*, dan penyusunan dokumentasi teknis, sementara perancangan arsitektur, logika inti sistem, serta validasi akhir sepenuhnya menjadi tanggung jawab tim.
