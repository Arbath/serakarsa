# Panduan Integrasi Hardware IoT & Protokol MQTT (`IOT_GUIDE.md`)

Dokumen ini menjadi acuan teknis untuk tim hardware/firmware (**ESP32 / mikrokontroler**) agar dapat terhubung ke broker **Mosquitto** dan berkomunikasi dengan backend **Serakarsa** (REST API, MQTT Worker, Celery Relay Scheduler, WebSocket/SSE Streaming, dan AI Agent **Sera**).

---

## 1. Arsitektur Komunikasi Hardware ↔ Backend

```text
┌───────────────────┐        MQTT (TCP/TLS atau WSS)        ┌────────────────────┐
│  Hardware ESP32   │ ◄───────────────────────────────────► │  Mosquitto Broker  │
│ (Sensor + Relay)  │                                       └─────────┬──────────┘
└───────────────────┘                                                 │ MQTT over WSS (port 443, /mqtt)
                                                                      ▼
                                            ┌────────────────────────────────────────────────┐
                                            │          Serakarsa Backend (FastAPI)           │
                                            │ • MqttWorker (subscribe "#", QoS 1)            │
                                            │ • PostgreSQL (device_sensor, device_relay)     │
                                            │ • SSE & WebSocket Stream Forwarder             │
                                            │ • Celery Worker (eksekusi jadwal relay UTC)    │
                                            │ • AI Agent Sera (baca sensor + kontrol HITL)   │
                                            └────────────────────────────────────────────────┘
```

- **Backend FastAPI** dan **Celery Worker** terhubung ke Mosquitto melalui **MQTT over WebSockets + TLS (`WSS`)** (default port `443`, path `/mqtt`).
- **Hardware ESP32** cukup terhubung ke **broker Mosquitto yang sama** menggunakan:
  - **MQTT over TLS (port `8883`)** atau **MQTT TCP (port `1883`, khusus jaringan lokal/dev)** — **direkomendasikan untuk ESP32** karena paling ringan di RAM (mis. `PubSubClient` + `WiFiClientSecure`).
  - **MQTT over WSS (port `443`, path `/mqtt`)** — opsional jika jaringan hanya membuka port HTTPS 443 (mis. dengan `esp_mqtt_client` di ESP-IDF).
- Broker Mosquitto otomatis merutekan pesan antar listener TCP/TLS dan WSS secara transparan selama topik dan broker-nya sama.

---

## 2. Prasyarat & Provisioning Perangkat (Mendapatkan UUID)

Sebelum mem-flash firmware ke ESP32, admin harus mendaftarkan perangkat, sensor, dan relay di backend agar mendapatkan **`device_id`**, **`sensor_id`**, dan **kode `relay`** (`R1`, `R2`, dst.):

1. **Daftarkan perangkat IoT** (`POST /api/iot/admin/device`, Bearer JWT admin):
   - Simpan `data.id` sebagai **`DEVICE_ID`** (UUIDv7, contoh: `0196a1b2-3c4d-7e8f-9a0b-1c2d3e4f5a6b`).
2. **Daftarkan setiap modul sensor** (`POST /api/iot/admin/device/{device_id}/sensor`):
   - Simpan masing-masing `data.id` sebagai **`SENSOR_ID`** (contoh: `SENSOR_ENV_ID` untuk DHT22, `SENSOR_SOIL_ID` untuk kelembapan tanah, `SENSOR_LIGHT_ID` untuk BH1750).
3. **Daftarkan setiap channel relay** (`POST /api/iot/admin/device/{device_id}/relay`):
   - Field `relay` wajib **1–3 karakter tanpa underscore (`_`)**, misalnya:
     - `R1` → Pompa Irigasi
     - `R2` → Kipas Ventilasi
     - `R3` → Mist Maker
     - `R4` → Grow Light
   - **Penting:** Backend hanya memperbarui status di database untuk kode `relay` yang sudah terdaftar pada `device_id` tersebut.

---

## 3. Parameter Koneksi MQTT untuk Hardware

| Parameter | Nilai Rekomendasi | Keterangan |
|---|---|---|
| **Broker Host** | Sama dengan `MQTT_HOST` backend | Hostname/IP broker Mosquitto Anda |
| **Port** | `8883` (MQTTS) / `1883` (MQTT lokal) / `443` (WSS `/mqtt`) | Sesuai listener Mosquitto yang dibuka untuk perangkat |
| **Username & Password** | Kredensial akun perangkat Mosquitto | Pastikan ACL memberi izin *subscribe* topik command dan *publish* topik telemetry milik `device/<device_id>/#` |
| **Client ID** | Unik per perangkat, mis. `esp32-<serial>` | Hindari Client ID bentrok karena broker akan memutus koneksi lama |
| **Keep-Alive** | `30` detik | Selaras dengan backend |
| **QoS** | `1` (*At Least Once*) | Wajib untuk perintah relay & status feedback agar pesan tidak hilang |
| **Retain** | `false` | Jangan set `retain=true` pada command agar perintah lama tidak berulang saat ESP32 reboot |
| **Clean Session** | `true` (atau `false` jika ingin antre command saat offline sebentar) | Gunakan `true` bila tidak ingin perintah usang dieksekusi setelah mati listrik lama |

---

## 4. Ringkasan Semua Topik MQTT

| Topik | Arah | Persist ke DB? | Stream ke Client? | Format Payload |
|---|---|---|---|---|
| `device/<device_id>/relay/command` | **Backend / Scheduler / Sera → ESP32** | Tidak (trigger aksi) | — | Plain-text `KEY=VALUE` per baris |
| `device/<device_id>/relay` | **WebSocket Client → Backend → ESP32** | Tidak | — | Teks perintah (format sama dengan `relay/command`) |
| `device/<device_id>/relay/telemetry` | **ESP32 → Backend** | **Ya** (`device_relay`) | Broadcast internal | Plain-text `KEY=VALUE` per baris |
| `device/<device_id>/sensor/<sensor_id>/telemetry` | **ESP32 → Backend** | **Ya** (`device_sensor`) | **Ya (SSE)** | **JSON object valid** |
| `device/<device_id>/telemetry` | **ESP32 → Backend** | Tidak | **Ya (WebSocket)** | JSON / teks bebas (real-time live stream) |

---

## 5. Perintah yang Diterima Hardware & Kewajiban Perangkat

### 5.1. Topik yang Wajib Di-subscribe oleh ESP32

1. **`device/<device_id>/relay/command`** *(Utama — wajib)*
   Sumber perintah:
   - Kontrol manual dari aplikasi Android / Web (`POST /api/iot/device/{device_id}/relay/command`)
   - Eksekusi jadwal otomatis dari **Celery Worker** (`device_relay_scheduler`)
   - Eksekusi perintah dari **AI Agent Sera** setelah user menyetujui *Human-in-the-Loop (HITL)*
2. **`device/<device_id>/relay`** *(Opsional — untuk kontrol langsung via WebSocket)*
   Sumber perintah:
   - Klien yang mengirim pesan teks melalui `WS /api/iot/stream/device/{device_id}`. Disarankan memprosesnya dengan handler parser yang sama.

### 5.2. Format Payload Perintah Relay

Backend mengirim payload **plain-text berbasis baris (`\n`)** yang dibentuk oleh `format_relay_mqtt_payload()`:

**a) Tanpa durasi (status ditahan hingga perintah berikutnya):**
```text
R1=ON
R2=OFF
```

**b) Dengan durasi dalam detik (contoh: nyalakan `R1` dan `R2` selama 180 detik):**
```text
R1=ON
R1_D=180
R2=ON
R2_D=180
```

**c) Mematikan relay dengan durasi (contoh: matikan `R1` selama 60 detik):**
```text
R1=OFF
R1_D=60
```

Aturan format:
- `<RELAY>` adalah kode relay 1–3 karakter (mis. `R1`, `R2`, `R3`, `R4`).
- Status selalu huruf kapital `ON` atau `OFF`.
- `<RELAY>_D` (opsional) adalah durasi dalam **satuan DETIK** (bilangan bulat positif `>= 1`).
- Satu payload dapat berisi **satu atau beberapa relay sekaligus**.

### 5.3. Checklist Tindakan yang WAJIB Dilakukan ESP32 Saat Menerima Perintah

1. **Parsing per baris:** Pisahkan payload berdasarkan `\n` (buang `\r` dan spasi di kiri/kanan). Abaikan baris kosong atau baris tanpa `=`.
2. **Pisahkan status & durasi:**
   - Baris tanpa `_` (mis. `R1=ON`) → perintah status untuk relay `R1`.
   - Baris berakhiran `_D` (mis. `R1_D=180`) → durasi timer dalam detik untuk relay `R1`.
   - *Catatan:* Parser sebaiknya membaca seluruh baris dalam 1 payload terlebih dahulu sebelum menjalankan timer agar urutan baris tetap aman.
3. **Ubah status GPIO aktuator:**
   - `ON` → aktifkan relay (perhatikan modul relay *active-LOW* vs *active-HIGH* pada hardware Anda!).
   - `OFF` → matikan relay dan batalkan timer aktif untuk relay tersebut bila tidak ada `_D`.
4. **Jalankan Timer Non-Blocking (`millis()`) jika `<RELAY>_D` disertakan:**
   - **Jangan** menggunakan `delay()` karena akan memutus koneksi MQTT dan menghambat perintah relay lain!
   - Simpan `expires_at = millis() + (duration_sec * 1000UL)` dan status akhir kebalikannya (`ON` → otomatis kembali `OFF`, `OFF` → otomatis kembali `ON`).
   - Jika perintah baru datang untuk relay yang sama saat timer masih berjalan, **timpa/reset** timer sebelumnya dengan perintah terbaru.
5. **Kirim Feedback Status (ACK) ke `device/<device_id>/relay/telemetry`:**
   - **Wajib** publish status aktual segera setelah perintah dieksekusi.
   - **Wajib** publish status aktual lagi tepat ketika timer durasi berakhir dan relay berubah status!
   - **Wajib** publish seluruh status relay saat ESP32 baru selesai boot & terhubung ke broker (sinkronisasi awal pasca mati listrik).

---

## 6. Data yang Dapat Terekam di Backend & Format Detailnya

### 6.1. Data Telemetri Sensor (`device_sensor`)

- **Topik:** `device/<device_id>/sensor/<sensor_id>/telemetry`
- **Penyimpanan DB:** Backend mem-parsing payload dengan `json.loads()`, lalu mengupdate:
  - `device_sensor.data` (kolom PostgreSQL `JSONB`)
  - `device_sensor.updated_at` (UTC timestamp `NOW()`)
- **Live Streaming:** Otomatis diteruskan secara real-time ke klien SSE di `GET /api/iot/stream/device/{device_id}/sensor/{sensor_id}` dalam format:
  ```json
  {
    "topic": "device/<device_id>/sensor/<sensor_id>/telemetry",
    "data": { "temperature": 28.4, "humidity": 69.2 }
  }
  ```
- **Format Payload Wajib:** **JSON valid** (objek key-value).

#### Rekomendasi Penamaan Key JSON Sensor (Selaras dengan Sera & SOP RAG)

Backend menyimpan **semua key JSON** secara fleksibel di kolom `JSONB`, dan AI Agent **Sera** membaca seluruh key tersebut secara otomatis. Gunakan nama key standar berikut agar pembacaan satuan & pencocokan SOP budidaya optimal:

| Jenis Sensor | Contoh Payload JSON | Satuan / Keterangan |
|---|---|---|
| **Suhu & Kelembapan Udara (DHT22 / SHT31)** | `{"temperature": 27.6, "humidity": 68.5}` | `temperature` otomatis diberi satuan `°C`, `humidity` otomatis diberi satuan `%` oleh Sera |
| **Kelembapan Tanah / Media** | `{"soil_moisture": 54.2}` | Persentase kelembapan media (`0–100` %) |
| **Intensitas Cahaya (BH1750 / LDR)** | `{"light_lux": 24500}` | Intensitas cahaya dalam `lux` |
| **Sensor Gabungan (Multi-sensor node)** | `{"temperature": 28.1, "humidity": 66.0, "soil_moisture": 58.5, "light_lux": 26800}` | Boleh digabung pada satu `sensor_id` maupun dipisah per modul `sensor_id` |
| **Nutrisi Hidroponik / Media (Opsional)** | `{"ph": 6.3, "ec": 1.8, "water_temp": 24.5}` | Tersimpan utuh di `JSONB` & dapat dibaca Sera |

> **Perhatian:**
> - Jangan mengirim nilai `NaN` atau `Infinity` (bukan JSON valid, akan ditolak parser backend). Validasi hasil baca sensor (`!isnan(t)`) di firmware sebelum publish.
> - Interval pengiriman yang disarankan: **setiap 10–30 detik** (atau lebih cepat 2–5 detik saat pemantauan aktif) agar hemat bandwidth dan beban tulis database.

---

### 6.2. Data Status Aktual Relay (`device_relay`)

- **Topik:** `device/<device_id>/relay/telemetry`
- **Penyimpanan DB:** Backend mem-parsing plain-text melalui `parse_relay_telemetry()` dan melakukan bulk update ke tabel `device_relay` pada `device_id` tersebut:
  - `status` → `"ON"` atau `"OFF"`
  - `updated_at` → UTC timestamp `NOW()`
  - `online_at` → diupdate ke `NOW()` bila status `"ON"` (tetap nilai lama bila `"OFF"`)
  - `offline_at` → diupdate ke `NOW()` bila status `"OFF"` (tetap nilai lama bila `"ON"`)

- **Format Payload Valid:**
  ```text
  OK:RELAY
  R1=ON
  R2=OFF
  R3=OFF
  R4=ON
  ```
- **Aturan Parser Backend (ketat):**
  - Baris kosong dan baris yang diawali `OK` diabaikan.
  - Wajib mengandung `=`.
  - `KEY` (sebelah kiri `=`) setelah di-trim harus memiliki panjang **1–3 karakter** (`R1`, `R2`, `R12`, dll.) dan **tidak mengandung `_`** (baris seperti `R1_D=180` otomatis diabaikan).
  - `VALUE` (sebelah kanan `=`) setelah di-trim & uppercase wajib persis **`ON`** atau **`OFF`**.
  - Baris yang tidak memenuhi syarat diabaikan tanpa menggagalkan baris lain yang valid.

---

### 6.3. Data Live Stream Umum Perangkat (WebSocket — Tidak Disimpan ke DB)

- **Topik:** `device/<device_id>/telemetry`
- **Kegunaan:** Diteruskan langsung secara real-time ke klien yang membuka `WS /api/iot/stream/device/{device_id}` (tidak menulis ke PostgreSQL).
- **Contoh Payload (opsional, untuk diagnostik/heartbeat live):**
  ```json
  {
    "uptime_sec": 14230,
    "wifi_rssi": -62,
    "free_heap": 198420,
    "relays": {"R1": "ON", "R2": "OFF", "R3": "OFF", "R4": "OFF"}
  }
  ```

---

## 7. Contoh Implementasi Firmware ESP32 (Arduino C++)

Cuplikan kerangka berikut menunjukkan alur koneksi MQTT TLS, subscribe perintah relay + timer non-blocking, kirim ACK relay, dan publish telemetri sensor JSON:

```cpp
#include <WiFi.h>
#include <WiFiClientSecure.h>
#include <PubSubClient.h>

// --- Konfigurasi Perangkat (ganti sesuai hasil provisioning API) ---
const char* WIFI_SSID       = "NAMA_WIFI";
const char* WIFI_PASS       = "PASSWORD_WIFI";
const char* MQTT_HOST       = "mqtt.teknohole.com";
const int   MQTT_PORT       = 8883; // MQTTS (atau 1883 jika TCP lokal)
const char* MQTT_USER       = "esp32_user";
const char* MQTT_PASS       = "esp32_pass";

const char* DEVICE_ID       = "0196a1b2-3c4d-7e8f-9a0b-1c2d3e4f5a6b";
const char* SENSOR_ENV_ID   = "0196a1b2-aaaa-7e8f-9a0b-1c2d3e4f5a6b";

// Topik MQTT
String TOPIC_RELAY_CMD;
String TOPIC_RELAY_WS;
String TOPIC_RELAY_TELEMETRY;
String TOPIC_SENSOR_ENV;
String TOPIC_DEVICE_LIVE;

struct RelayChannel {
  const char* code;      // Harus cocok dengan kolom `relay` di DB (maks 3 char)
  int pin;
  bool activeLow;        // true untuk modul relay umumnya
  bool isOn;
  bool hasTimer;
  unsigned long expiresAt;
  bool revertToOn;
};

RelayChannel relays[] = {
  {"R1", 26, true, false, false, 0, false}, // Pompa Irigasi
  {"R2", 27, true, false, false, 0, false}, // Kipas Ventilasi
  {"R3", 14, true, false, false, 0, false}, // Mist Maker
  {"R4", 12, true, false, false, 0, false}, // Grow Light
};
const int RELAY_COUNT = sizeof(relays) / sizeof(relays[0]);

WiFiClientSecure espClient;
PubSubClient mqtt(espClient);
unsigned long lastSensorPublish = 0;

void applyRelayPin(RelayChannel& r, bool on) {
  r.isOn = on;
  digitalWrite(r.pin, r.activeLow ? (on ? LOW : HIGH) : (on ? HIGH : LOW));
}

void publishRelayTelemetry() {
  String payload = "OK:RELAY\n";
  for (int i = 0; i < RELAY_COUNT; i++) {
    payload += String(relays[i].code) + "=" + (relays[i].isOn ? "ON" : "OFF") + "\n";
  }
  mqtt.publish(TOPIC_RELAY_TELEMETRY.c_str(), payload.c_str(), false);
}

void handleRelayCommandPayload(const String& payload) {
  // Pass 1: Baca durasi (<RELAY>_D=<detik>)
  long durations[RELAY_COUNT];
  for (int i = 0; i < RELAY_COUNT; i++) durations[i] = -1;

  int start = 0;
  while (start < (int)payload.length()) {
    int nl = payload.indexOf('\n', start);
    String line = (nl < 0) ? payload.substring(start) : payload.substring(start, nl);
    start = (nl < 0) ? payload.length() : nl + 1;
    line.trim();
    int eq = line.indexOf('=');
    if (eq <= 0) continue;

    String key = line.substring(0, eq); key.trim(); key.toUpperCase();
    String val = line.substring(eq + 1); val.trim(); val.toUpperCase();

    if (key.endsWith("_D")) {
      String code = key.substring(0, key.length() - 2);
      long sec = val.toInt();
      if (sec > 0) {
        for (int i = 0; i < RELAY_COUNT; i++) {
          if (code == relays[i].code) durations[i] = sec;
        }
      }
    }
  }

  // Pass 2: Terapkan status ON/OFF & set timer non-blocking bila ada durasi
  bool changed = false;
  start = 0;
  while (start < (int)payload.length()) {
    int nl = payload.indexOf('\n', start);
    String line = (nl < 0) ? payload.substring(start) : payload.substring(start, nl);
    start = (nl < 0) ? payload.length() : nl + 1;
    line.trim();
    int eq = line.indexOf('=');
    if (eq <= 0) continue;

    String key = line.substring(0, eq); key.trim(); key.toUpperCase();
    String val = line.substring(eq + 1); val.trim(); val.toUpperCase();
    if (key.indexOf('_') >= 0 || (val != "ON" && val != "OFF")) continue;

    bool targetOn = (val == "ON");
    for (int i = 0; i < RELAY_COUNT; i++) {
      if (key == relays[i].code) {
        applyRelayPin(relays[i], targetOn);
        if (durations[i] > 0) {
          relays[i].hasTimer = true;
          relays[i].expiresAt = millis() + (unsigned long)durations[i] * 1000UL;
          relays[i].revertToOn = !targetOn;
        } else {
          relays[i].hasTimer = false;
        }
        changed = true;
      }
    }
  }

  if (changed) {
    publishRelayTelemetry(); // Wajib kirim ACK status terbaru ke backend
  }
}

void onMqttMessage(char* topic, byte* payload, unsigned int length) {
  String msg;
  msg.reserve(length);
  for (unsigned int i = 0; i < length; i++) msg += (char)payload[i];

  String t(topic);
  if (t == TOPIC_RELAY_CMD || t == TOPIC_RELAY_WS) {
    handleRelayCommandPayload(msg);
  }
}

void checkRelayTimers() {
  unsigned long now = millis();
  bool reverted = false;
  for (int i = 0; i < RELAY_COUNT; i++) {
    if (relays[i].hasTimer && (long)(now - relays[i].expiresAt) >= 0) {
      relays[i].hasTimer = false;
      applyRelayPin(relays[i], relays[i].revertToOn);
      reverted = true;
    }
  }
  if (reverted) {
    publishRelayTelemetry(); // Laporkan ke DB bahwa durasi telah selesai
  }
}

void publishSensorTelemetry(float tempC, float rh, float soilPct, int lux) {
  if (isnan(tempC) || isnan(rh)) return;
  char jsonBuf[192];
  snprintf(
    jsonBuf,
    sizeof(jsonBuf),
    "{\"temperature\":%.1f,\"humidity\":%.1f,\"soil_moisture\":%.1f,\"light_lux\":%d}",
    tempC, rh, soilPct, lux
  );
  mqtt.publish(TOPIC_SENSOR_ENV.c_str(), jsonBuf, false);
}

void ensureMqttConnected() {
  while (!mqtt.connected()) {
    String clientId = String("esp32-") + DEVICE_ID;
    if (mqtt.connect(clientId.c_str(), MQTT_USER, MQTT_PASS)) {
      mqtt.subscribe(TOPIC_RELAY_CMD.c_str(), 1);
      mqtt.subscribe(TOPIC_RELAY_WS.c_str(), 1);
      publishRelayTelemetry(); // Sinkronisasi status awal saat baru terhubung
    } else {
      delay(3000);
    }
  }
}

void setup() {
  TOPIC_RELAY_CMD       = String("device/") + DEVICE_ID + "/relay/command";
  TOPIC_RELAY_WS        = String("device/") + DEVICE_ID + "/relay";
  TOPIC_RELAY_TELEMETRY = String("device/") + DEVICE_ID + "/relay/telemetry";
  TOPIC_SENSOR_ENV      = String("device/") + DEVICE_ID + "/sensor/" + SENSOR_ENV_ID + "/telemetry";
  TOPIC_DEVICE_LIVE     = String("device/") + DEVICE_ID + "/telemetry";

  for (int i = 0; i < RELAY_COUNT; i++) {
    pinMode(relays[i].pin, OUTPUT);
    applyRelayPin(relays[i], false); // Default aman: semua aktuator OFF saat boot
  }

  WiFi.begin(WIFI_SSID, WIFI_PASS);
  while (WiFi.status() != WL_CONNECTED) delay(500);

  // Untuk produksi, pasang root CA sertifikat broker dengan espClient.setCACert(ROOT_CA)
  espClient.setInsecure();
  mqtt.setServer(MQTT_HOST, MQTT_PORT);
  mqtt.setKeepAlive(30);
  mqtt.setCallback(onMqttMessage);
}

void loop() {
  ensureMqttConnected();
  mqtt.loop();
  checkRelayTimers();

  if (millis() - lastSensorPublish >= 15000UL) {
    lastSensorPublish = millis();
    // Ganti dengan pembacaan sensor fisik Anda (DHT22/SHT31, soil moisture, BH1750)
    publishSensorTelemetry(28.4, 68.0, 56.5, 24500);
  }
}
```

---

## 8. Cara Uji Simulasi Tanpa Hardware (`mosquitto_pub` / `mosquitto_sub`)

Anda dapat menguji integrasi backend secara penuh sebelum hardware ESP32 tersedia:

### 1. Simulasikan ESP32 Mendengarkan Perintah Relay
```bash
mosquitto_sub -h <MQTT_HOST> -p 8883 --capath /etc/ssl/certs \
  -u <MQTT_USER> -P <MQTT_PASS> \
  -t "device/<DEVICE_ID>/relay/command" -q 1 -v
```
Lalu kirim perintah dari API (`POST /api/iot/device/<DEVICE_ID>/relay/command`) atau melalui **AI Agent Sera** (setelah menekan *Setujui & Jalankan*) — Anda akan langsung melihat payload `R1=ON\nR1_D=180\n` masuk!

### 2. Simulasikan ESP32 Mengirim Telemetri Sensor (Terekam ke DB + SSE)
```bash
mosquitto_pub -h <MQTT_HOST> -p 8883 --capath /etc/ssl/certs \
  -u <MQTT_USER> -P <MQTT_PASS> -q 1 \
  -t "device/<DEVICE_ID>/sensor/<SENSOR_ID>/telemetry" \
  -m '{"temperature":33.5,"humidity":48.0,"soil_moisture":44.0,"light_lux":28000}'
```
Verifikasi hasilnya via `GET /api/iot/device/<DEVICE_ID>/sensor` atau tanyakan langsung ke **Sera** (*"Cek sensor greenhouse saya sekarang"*).

### 3. Simulasikan ESP32 Mengirim Feedback Status Relay (Terekam ke DB)
```bash
mosquitto_pub -h <MQTT_HOST> -p 8883 --capath /etc/ssl/certs \
  -u <MQTT_USER> -P <MQTT_PASS> -q 1 \
  -t "device/<DEVICE_ID>/relay/telemetry" \
  -m $'OK:RELAY\nR1=ON\nR2=OFF\n'
```
Verifikasi via `GET /api/iot/device/<DEVICE_ID>/relay` — kolom `status`, `online_at` (`R1`), `offline_at` (`R2`), dan `updated_at` akan langsung terbarui!

---

## 9. Checklist Keamanan & Keandalan Hardware

- **Fail-safe saat boot:** Pastikan semua pin aktuator (terutama pompa & *mist maker*) diinisialisasi ke `OFF` saat ESP32 menyala atau reset.
- **Batasan durasi pengaman (Watchdog):** Sebaiknya pasang batas maksimum durasi penyalaan pompa di firmware (mis. maksimal 15–30 menit) sebagai proteksi fisik apabila koneksi internet terputus saat pompa menyala tanpa parameter `_D`.
- **Verifikasi TLS:** Di produksi, ganti `espClient.setInsecure()` dengan `espClient.setCACert(...)` menggunakan Root CA broker Mosquitto Anda.
- **ACL Mosquitto:** Batasi akun MQTT setiap perangkat agar hanya memiliki izin baca pada `device/<device_id>/relay/#` dan izin tulis pada `device/<device_id>/+/telemetry` serta `device/<device_id>/sensor/+/telemetry`.
