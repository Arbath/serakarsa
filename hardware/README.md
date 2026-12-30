# AgroAgent — Hardware & IoT Firmware (C++ ESP32)

[← Kembali ke Dokumentasi Utama Monorepo](../README.md)

Direktori `hardware/` berisi kode sumber **firmware C++ untuk mikrokontroler ESP32** yang bertugas menghubungkan lingkungan fisik greenhouse ke sistem AgroAgent. Firmware ini membaca data sensor lingkungan secara berkala, mengirimkannya ke [Backend FastAPI](../backend/README.md), serta mengeksekusi perintah kontrol aktuator relay (baik dari kontrol manual pengguna maupun aksi AI Agent yang telah disetujui melalui *Human-in-the-Loop*).

---

## 1. Tech Stack & Perangkat Keras

- **Bahasa Pemrograman:** C++ (`.cpp` / `.h` / `.ino`)
- **Mikrokontroler:** ESP32 (Wi-Fi terintegrasi)
- **Framework / Toolchain:** Arduino Framework for ESP32 atau PlatformIO
- **Komunikasi Jaringan:** Wi-Fi + HTTP/HTTPS REST API (JSON) ke server Backend FastAPI
- **Sensor Lingkungan Greenhouse:**
  - Sensor suhu & kelembapan udara (mis. DHT22 / SHT3x)
  - Sensor kelembapan tanah (*soil moisture sensor*)
  - Sensor intensitas cahaya (mis. BH1750 / LDR)
- **Aktuator (Modul Relay Multi-Channel):**
  - Pompa air irigasi
  - Kipas ventilasi
  - *Mist maker* / pelembap udara
  - Lampu *grow light*

---

## 2. Alur Kerja Firmware ESP32

1. **Inisialisasi Perangkat:** Menginisialisasi pin GPIO sensor dan modul relay (dengan kondisi awal aman / *fail-safe* OFF), lalu menyambungkan ESP32 ke jaringan Wi-Fi lokal.
2. **Pembacaan Sensor Berkala:** Membaca nilai suhu udara, kelembapan udara, kelembapan tanah, dan intensitas cahaya sesuai interval sampling yang dikonfigurasi.
3. **Pengiriman Telemetri (Sensor Telemetry):** Mengemas hasil pembacaan dalam format JSON dan mengirimkannya ke endpoint backend FastAPI dengan menyertakan identitas perangkat (`DEVICE_ID`) serta header otentikasi `IOT_API_KEY`.
4. **Pengambilan & Eksekusi Perintah Relay:** Memeriksa perintah kontrol aktuator terbaru dari backend (hasil kontrol manual aplikasi Android atau aksi AI Agent yang sudah berstatus *Approved*), lalu mengubah kondisi pin GPIO relay serta melaporkan kembali status eksekusi aktual ke backend.
5. **Penanganan Koneksi & Keamanan:** Melakukan *auto-reconnect* apabila koneksi Wi-Fi terputus dan menjaga durasi aktif aktuator (misalnya batas waktu pompa irigasi) agar tetap aman bagi tanaman.

---

## 3. Prasyarat (Prerequisites)

- **PlatformIO** (ekstensi VS Code) **atau** **Arduino IDE** (v2.x disarankan)
- **ESP32 Board Package** (`espressif32` di PlatformIO atau *Espressif ESP32 Board Manager* di Arduino IDE)
- **Driver USB-to-Serial** (CP210x atau CH340, sesuai chip USB pada board ESP32 Anda)
- Board **ESP32**, kabel data USB, modul sensor, dan modul relay
- Server **Backend FastAPI** aktif dalam jaringan yang dapat dijangkau ESP32 (lihat [backend/README.md](../backend/README.md))

---

## 4. Konfigurasi Firmware

Sebelum melakukan kompilasi dan *flashing* ke board ESP32, sesuaikan parameter konfigurasi pada berkas konfigurasi/header firmware:

```cpp
// Konfigurasi Wi-Fi
const char* WIFI_SSID     = "NAMA_WIFI_ANDA";
const char* WIFI_PASSWORD = "PASSWORD_WIFI_ANDA";

// Konfigurasi Backend AgroAgent (FastAPI)
const char* API_BASE_URL  = "http://192.168.1.x:8000";
const char* IOT_API_KEY   = "kunci_otentikasi_perangkat_iot";
const char* DEVICE_ID     = "greenhouse-a-node-01";
```

Pastikan pula **pemetaan pin GPIO** untuk setiap sensor dan channel relay telah disesuaikan dengan rangkaian kabel (*wiring*) fisik pada board ESP32 Anda.

> **Penting:** Jangan mengunggah kredensial Wi-Fi asli maupun `IOT_API_KEY` produksi ke repositori publik.

---

## 5. Build, Flash & Monitoring

### Opsi A — Menggunakan PlatformIO (VS Code / CLI)

1. Buka folder `hardware/` di VS Code dengan ekstensi PlatformIO, atau masuk via terminal:
   ```bash
   cd hardware
   ```
2. Kompilasi dan unggah (*flash*) firmware ke ESP32:
   ```bash
   pio run --target upload
   ```
3. Pantau log perangkat melalui Serial Monitor:
   ```bash
   pio device monitor --baud 115200
   ```

### Opsi B — Menggunakan Arduino IDE

1. Buka berkas proyek/sketch ESP32 di dalam folder `hardware/` menggunakan **Arduino IDE**.
2. Pilih board yang sesuai pada **Tools > Board > ESP32 Arduino** (mis. *ESP32 Dev Module*) dan pilih **Port** USB yang terdeteksi.
3. Pasang library sensor dan JSON yang dibutuhkan (mis. `ArduinoJson`, library sensor DHT/BH1750) melalui **Library Manager**.
4. Klik **Verify** untuk kompilasi, lalu klik **Upload** untuk *flashing* ke ESP32.
5. Buka **Serial Monitor** dengan baud rate **`115200`** untuk memeriksa status koneksi Wi-Fi, data telemetri sensor, dan log perubahan aktuator relay.
