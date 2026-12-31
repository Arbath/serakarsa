# Serakarsa — Backend & AI Agent (Python FastAPI)

[← Kembali ke Dokumentasi Utama Monorepo](../README.md)

Direktori `backend/` berisi layanan server **REST API** dan mesin orkestrasi **AI Agent** Serakarsa yang dibangun menggunakan **Python** dan **FastAPI**. Layanan ini menjadi pusat penghubung antara [Aplikasi Android (Kotlin)](../android/README.md) dan [Perangkat IoT ESP32 (C++)](../hardware/README.md), sekaligus mengelola penalaran agen AI dengan **LangChain** dan **DeepSeek-V4.1-Flash-1214**.

---

## 1. Tech Stack

- **Bahasa Pemrograman:** Python 3.10+
- **Web Framework:** FastAPI
- **Server ASGI:** Uvicorn
- **Validasi Data & Skema:** Pydantic
- **AI Agent Orchestration:** LangChain (*Tool Calling* & *Task Decomposition*)
- **LLM Engine:** DeepSeek-V4.1-Flash-1214
- **Autentikasi:** JWT (`HS256`) untuk klien Android & `IOT_API_KEY` untuk autentikasi perangkat IoT
- **Database:** PostgreSQL

---

## 2. Tanggung Jawab & Modul Utama

- **Auth Service:** Registrasi pengguna, login, penerbitan serta verifikasi *access token* JWT.
- **IoT Device & Zone Management:** CRUD node perangkat IoT (sensor dan modul relay) serta pengelompokannya per zona greenhouse.
- **Sensor Telemetry Ingestion & Query:** Menerima data pembacaan sensor dari perangkat ESP32 (suhu udara, kelembapan udara, kelembapan tanah, intensitas cahaya) dan menyediakan data *real-time* maupun riwayat ke aplikasi Android.
- **Actuator Relay Control:** Mengelola status dan antrean perintah aktuator (pompa air, kipas ventilasi, *mist maker*, *grow light*) baik dari kontrol manual maupun eksekusi agen AI.
- **AI Agent (Sera) & Human-in-the-Loop Orchestrator:**
  - Menerjemahkan instruksi bahasa alami pengguna menjadi pemanggilan *tool* native FastAPI untuk kontrol relay/jadwal IoT, baca sensor, profil akun, reset password, notifikasi, hingga manajemen admin.
  - Dilengkapi **RAG Panduan Budidaya (SOP)** berbasis **FAISS Lokal** (`search_cultivation_guide`, dokumen di `knowledge/`) agar rekomendasi ambang batas sensor dan aksi relay berbasis SOP terkurasi. Lihat panduan lengkap di [`RAG_GUIDE.md`](./RAG_GUIDE.md).
  - Menyusun rencana aksi mutasi dalam status menunggu persetujuan (*pending approval*) dengan event SSE `approval_required` dan endpoint `POST /api/agent/chat/approval/{approval_id}` serta dukungan konfirmasi langsung lewat chat.
  - Mengalirkan respons real-time via SSE (`GET /api/agent/chat/response`) dengan Redis Pub/Sub + replay buffer (`Last-Event-ID`).

---

## 3. Prasyarat (Prerequisites)

- **Python 3.10+**
- **pip** (Python Package Manager)
- **PostgreSQL 14+** (lokal maupun *remote server*)
- **API Key DeepSeek** aktif untuk mengakses model `DeepSeek-V4.1-Flash-1214`

---

## 4. Konfigurasi Environment (`.env`)

Salin berkas template `.env.example` menjadi `.env` di dalam direktori `backend/`, lalu lengkapi nilainya. Jangan mengunggah berkas `.env` asli ke repositori publik.

```env
# Konfigurasi Aplikasi
APP_NAME=Serakarsa Greenhouse API
APP_ENV=development
APP_HOST=0.0.0.0
APP_PORT=8000

# Keamanan / Autentikasi (JWT)
SECRET_KEY=ganti_dengan_secret_key_acak_yang_kuat
ALGORITHM=HS256
ACCESS_TOKEN_EXPIRE_MINUTES=60

# Konfigurasi Database (PostgreSQL)
DATABASE_URL=postgresql://postgres:password@localhost:5432/serakarsa

# Konfigurasi LLM (DeepSeek via LangChain)
DEEPSEEK_API_KEY=masukkan_api_key_deepseek_anda
DEEPSEEK_MODEL=DeepSeek-V4.1-Flash-1214
DEEPSEEK_BASE_URL=https://api.deepseek.com/v1

# Konfigurasi IoT / Hardware
IOT_API_KEY=kunci_otentikasi_perangkat_iot
```

---

## 5. Instalasi & Menjalankan Server

1. Masuk ke direktori `backend/`:
   ```bash
   cd backend
   ```
2. Buat dan aktifkan *virtual environment* (Python 3.13):
   ```bash
   python3.13 -m venv .venv
   # Linux/macOS
   source .venv/bin/activate
   # Windows
   .venv\Scripts\activate
   ```
3. Pasang paket proyek dan seluruh *dependency* (termasuk *dev tools* untuk pengujian):
   ```bash
   pip install -e ".[dev]"
   ```
4. Buat database PostgreSQL (mis. `serakarsa`) dan pastikan Redis aktif, lalu siapkan konfigurasi environment serta jalankan migrasi database:
   ```bash
   cp .env.example .env
   alembic upgrade head
   ```
5. Jalankan server pengembangan FastAPI dengan Uvicorn:
   ```bash
   python -m uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
   ```
6. (Opsional, untuk penjadwalan relay otomatis berbasis Celery + Redis yang tersinkronisasi ke PostgreSQL) jalankan Celery worker dan Celery beat di terminal terpisah:
   ```bash
   celery -A app.workers.celery_app:celery_app worker --loglevel=info
   celery -A app.workers.celery_app:celery_app beat --loglevel=info --schedule=/tmp/celerybeat-schedule
   ```
   Untuk komunikasi broker Mosquitto via WSS, atur `MQTT_HOST`, `MQTT_PORT` (default `443`), `MQTT_TRANSPORT=websockets`, `MQTT_USE_TLS=true`, `MQTT_WS_PATH=/mqtt`, `MQTT_USER`, dan `MQTT_PASSWORD` di `.env`.

---

## 6. Dokumentasi API Interaktif

Setelah server berjalan di port `8000`, dokumentasi OpenAPI yang dihasilkan otomatis oleh FastAPI dapat diakses melalui:

- **Swagger UI:** `http://localhost:8000/docs`
- **ReDoc:** `http://localhost:8000/redoc`

---

## 7. Integrasi Antar Modul

- **Dengan Android (`android/`):** Aplikasi Kotlin berkomunikasi melalui REST API (JSON) dengan header `Authorization: Bearer <token>`.
- **Dengan Hardware ESP32 (`hardware/`):** Firmware ESP32 berkomunikasi dua arah melalui broker Mosquitto MQTT (mengirim telemetri sensor JSON & status relay, serta menerima perintah aktuator/durasi). Lihat protokol lengkap di [`IOT_GUIDE.md`](./IOT_GUIDE.md).

---

## 8. Docker & Rilis Container Otomatis (GitHub Actions)

### Menjalankan Secara Lokal dengan Docker

```bash
cd backend

# Build image
docker build -t serakarsa-backend:local .

# (Opsional) Jalankan migrasi database
docker run --rm --env-file .env serakarsa-backend:local alembic upgrade head

# Jalankan server API
docker run -d --name serakarsa-backend --env-file .env -p 8000:8000 serakarsa-backend:local
```

### Cara Memicu Rilis Container ke GHCR

Repositori ini menggunakan workflow [`.github/workflows/release-backend.yml`](../.github/workflows/release-backend.yml) untuk mem-build `backend/Dockerfile` dan mempublikasikan container image ke **GitHub Container Registry (`ghcr.io`)**. Tidak diperlukan secret tambahan karena workflow menggunakan `GITHUB_TOKEN` bawaan.

Workflow akan terpicu secara otomatis ketika tag Git baru dengan pola **`v<major>.<minor>.<patch>-be`** (contoh: `v0.0.0-be`, `v1.0.0-be`) di-push ke repositori:

```bash
# Pastikan berada di branch/commit yang ingin dirilis
git checkout main
git pull origin main

# Buat dan push tag rilis Backend
git tag v0.0.0-be
git push origin v0.0.0-be
```

### Mengunduh & Menjalankan Image Rilis

Setelah workflow selesai, image tersedia di `ghcr.io/<owner>/<repo>/backend` dengan tag `<tag-penuh>` (mis. `v0.0.0-be`), `<semver>` (mis. `0.0.0`), `<major>.<minor>` (mis. `0.0`), `latest`, dan `sha-<commit>`:

```bash
docker pull ghcr.io/<owner>/<repo>/backend:v0.0.0-be
docker run -d --name serakarsa-backend --env-file .env -p 8000:8000 ghcr.io/<owner>/<repo>/backend:v0.0.0-be
```
