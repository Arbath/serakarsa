# Serakarsa Greenhouse Automation

**Solusi Otomasi & Kontrol IoT Greenhouse Berbasis AI Agent (*Human-in-the-Loop*)**

---

## 1. Overview

**Serakarsa** adalah sistem otomasi cerdas untuk lingkungan greenhouse yang menghubungkan perangkat IoT **ESP32 (C++)**, layanan **Backend & AI Agent (Python FastAPI + LangChain + DeepSeek)**, serta aplikasi mobile **Android (Kotlin)**.

Melalui asisten AI **Sera**, sistem tidak sekadar menjadi chatbot teks, melainkan mampu membaca telemetri sensor secara *real-time*, merujuk panduan budidaya (SOP) berbasis **RAG (FAISS)**, menyusun rencana aksi melalui *tool calling*, menjadwalkan aktuator, serta menerapkan gerbang persetujuan manusia (**Human-in-the-Loop**) sebelum mengeksekusi aksi kritis pada aktuator relay.

```text
┌──────────────────────┐    REST API / SSE (JWT)     ┌──────────────────────────────┐
│   Android Client     │ ◄─────────────────────────► │   Backend & AI Agent (Sera)  │
│  (android/, Kotlin)  │                             │     (backend/, FastAPI)      │
└──────────────────────┘                             │ • Auth, IoT, Scheduler, RAG  │
                                                     └──────────────┬───────────────┘
                                                                    │ MQTT (Mosquitto)
                                                                    ▼
                                                     ┌──────────────────────────────┐
                                                     │   Hardware ESP32 (C++)       │
                                                     │   (hardware/, Sensor+Relay)  │
                                                     └──────────────────────────────┘
```

---

## 2. Struktur Monorepo & Peta Dokumentasi

Repositori ini menggunakan struktur **monorepo** yang memisahkan pengembangan ke dalam tiga modul utama. Detail arsitektur, *tech stack*, prasyarat, konfigurasi, hingga cara menjalankan masing-masing komponen tersedia pada dokumentasi modul terkait:

```text
.
├── android/                  # Aplikasi mobile Android (Kotlin)
│   └── README.md
├── backend/                  # REST API, MQTT Worker, Scheduler, RAG & AI Agent (FastAPI)
│   ├── README.md
│   ├── IOT_GUIDE.md          # Panduan protokol MQTT & provisioning hardware
│   └── RAG_GUIDE.md          # Panduan arsitektur RAG (FAISS) & tooling Sera
├── hardware/                 # Firmware IoT mikrokontroler ESP32 (C++)
│   └── README.md
└── README.md                 # Ringkasan & indeks utama monorepo
```

| Modul | Stack Utama | Peran dalam Sistem | Dokumentasi Detail |
| :--- | :--- | :--- | :--- |
| [`android/`](./android) | Kotlin, Jetpack, Gradle | Antarmuka pengguna: autentikasi, monitoring sensor, kontrol relay manual, chat AI Agent, dan dialog *Human-in-the-Loop*. | [android/README.md](./android/README.md) |
| [`backend/`](./backend) | Python, FastAPI, PostgreSQL, Redis, Celery, LangChain, FAISS | Server REST API & SSE, autentikasi JWT, manajemen perangkat/telemetri, penjadwalan relay, RAG SOP budidaya, dan orkestrasi AI Agent **Sera**. | [backend/README.md](./backend/README.md) |
| [`hardware/`](./hardware) | C++, ESP32 (PlatformIO / Arduino) | Firmware ESP32 untuk pembacaan sensor lingkungan greenhouse dan eksekusi kontrol aktuator relay. | [hardware/README.md](./hardware/README.md) |

### Panduan Teknis Tambahan

- **Integrasi Hardware & MQTT:** Protokol topik MQTT, format payload telemetri/perintah relay, serta provisioning `device_id`, `sensor_id`, dan kode relay → [backend/IOT_GUIDE.md](./backend/IOT_GUIDE.md)
- **RAG & Tooling AI Agent Sera:** Arsitektur pencarian panduan budidaya (SOP) berbasis FAISS lokal, pembaruan `knowledge/`, dan penambahan LangChain Tool → [backend/RAG_GUIDE.md](./backend/RAG_GUIDE.md)

---

## 3. Fitur Utama

- **Autentikasi & Otorisasi (JWT):** Registrasi, login, pengelolaan akun, dan proteksi akses perangkat greenhouse berbasis token JWT.
- **Manajemen Perangkat IoT:** Pengelolaan node perangkat ESP32 (sensor & channel relay) per zona greenhouse.
- **Monitoring Sensor Real-Time:** Pemantauan data lingkungan greenhouse (suhu udara, kelembapan udara, kelembapan tanah, intensitas cahaya) beserta riwayat pembacaan.
- **Kontrol & Penjadwalan Aktuator Relay:** Pengendalian pompa air, kipas ventilasi, *mist maker*, dan *grow light* secara manual, terjadwal otomatis, maupun melalui agen AI.
- **AI Agent Sera (Tool Calling + RAG):** Menerjemahkan instruksi bahasa alami petani menjadi pengecekan sensor, rujukan SOP budidaya terkurasi, dan penyusunan rencana aksi.
- **Human-in-the-Loop (Approval Gate):** Meminta persetujuan pengguna (*Approve* / *Reject*) sebelum agen AI mengeksekusi tindakan mutasi atau aksi kritis pada aktuator.

---

## 4. Memulai (Quick Start)

Clone repositori terlebih dahulu:

```bash
git clone https://github.com/Arbath/serakarsa.git
cd serakarsa
```

Setelah itu, ikuti panduan setup, prasyarat, dan konfigurasi pada modul yang ingin dijalankan:

| Modul | Prasyarat & Tech Stack | Konfigurasi | Instalasi & Menjalankan |
| :--- | :--- | :--- | :--- |
| **Backend (`backend/`)** | [Tech Stack](./backend/README.md#1-tech-stack) · [Prasyarat](./backend/README.md#3-prasyarat-prerequisites) | [Environment `.env`](./backend/README.md#4-konfigurasi-environment-env) (`backend/.env.example`) | [Instalasi & Server](./backend/README.md#5-instalasi--menjalankan-server) · [Swagger/ReDoc](./backend/README.md#6-dokumentasi-api-interaktif) · [Docker](./backend/README.md#8-docker--rilis-container-otomatis-github-actions) |
| **Android (`android/`)** | [Tech Stack](./android/README.md#1-tech-stack) · [Prasyarat](./android/README.md#4-prasyarat-prerequisites) | [Konfigurasi `BASE_URL`](./android/README.md#5-konfigurasi--cara-menjalankan) | [Build & Run Android Studio](./android/README.md#5-konfigurasi--cara-menjalankan) |
| **Hardware (`hardware/`)** | [Perangkat & Stack](./hardware/README.md#1-tech-stack--perangkat-keras) · [Prasyarat](./hardware/README.md#3-prasyarat-prerequisites) | [Konfigurasi Firmware](./hardware/README.md#4-konfigurasi-firmware) · [Protokol MQTT](./backend/IOT_GUIDE.md) | [Build, Flash & Serial Monitor](./hardware/README.md#5-build-flash--monitoring) |

---

## 5. Alur Penggunaan (End-to-End)

1. **Login ke Aplikasi:** Masuk ke aplikasi Android menggunakan akun demo atau akun baru.
2. **Cek Perangkat & Sensor:** Pastikan node sensor dan modul relay ESP32 aktif pada dashboard monitoring.
3. **Kirim Instruksi ke AI Agent Sera:** Tulis perintah bahasa alami pada layar asisten, misalnya:
   > *"Tolong cek suhu dan kelembapan tanah di Greenhouse A. Jika tanah terlalu kering, nyalakan pompa irigasi selama 10 menit."*
4. **Penalaran, RAG & Tool Calling:** Sera membaca telemetri sensor terbaru, memeriksa panduan budidaya (SOP) bila diperlukan, dan menyusun rencana aksi relay.
5. **Persetujuan Manusia (*Human-in-the-Loop*):** Aplikasi menampilkan permintaan konfirmasi tindakan kritis; pengguna memilih **Setujui (*Approve*)** untuk mengirim perintah ke ESP32 atau **Tolak (*Reject*)** untuk membatalkan.
6. **Verifikasi Status:** Status aktuator relay dan riwayat eksekusi diperbarui secara *real-time* di aplikasi.

---

## 6. Rilis & CI/CD (GitHub Actions)

Workflow rilis otomatis dipicu melalui *push* tag Git terpisah untuk masing-masing komponen. Konfigurasi *secrets*, proses build, dan cara mengunduh artefak rilis dijelaskan di README modul terkait:

| Komponen | Pola Tag | Contoh Tag | Target Rilis | Panduan Lengkap |
| :--- | :--- | :--- | :--- | :--- |
| Android APK (`android/`) | `v*.*.*-fe` | `v0.0.0-fe` | **GitHub Releases** (`serakarsa-<tag>.apk`) | [android/README.md](./android/README.md#7-rilis-apk-otomatis-github-actions) |
| Backend Container (`backend/`) | `v*.*.*-be` | `v0.0.0-be` | **GitHub Container Registry** (`ghcr.io/<owner>/<repo>/backend`) | [backend/README.md](./backend/README.md#8-docker--rilis-container-otomatis-github-actions) |

---

## 7. Demo Credentials

Gunakan kredensial akun demo berikut untuk pengujian cepat (*smoke test*) tanpa perlu registrasi baru:

| Peran | Email / Username | Password |
| :--- | :--- | :--- |
| Demo Petani / User | `demo.petani@example.com` | `AgroDemo2026!` |

> **Catatan:** Data pada akun demo bersifat sintetis/dummy untuk keperluan pengujian.

---

## 8. Lisensi & Ucapan Terima Kasih

### Lisensi
Proyek ini dilisensikan di bawah **MIT License**.

### Ucapan Terima Kasih & Atribusi
- **Tech League 2026** — Diselenggarakan oleh **Google Developer Group on Campus IPB University**.
- Ekosistem *open-source* yang mendukung proyek ini: **Kotlin**, **Android Jetpack**, **FastAPI**, **LangChain**, **FAISS**, **Mosquitto MQTT**, **ESP32 / Arduino-ESP32**, dan model **DeepSeek**.
- **Deklarasi Alat Bantu AI:** Selama proses pengembangan, tim memanfaatkan alat bantu AI untuk membantu penulisan kode, *debugging*, *refactoring*, dan penyusunan dokumentasi teknis, sementara perancangan arsitektur, logika inti sistem, serta validasi akhir sepenuhnya menjadi tanggung jawab tim.
