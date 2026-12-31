# Panduan Developer RAG & Tooling Agen AI Sera (`backend/`)

Dokumen ini menjelaskan arsitektur **Retrieval-Augmented Generation (RAG)** berbasis **FAISS Lokal** untuk panduan budidaya (SOP) Serakarsa, alasan teknis pemilihan arsitektur, roadmap migrasi ke `pgvector`, cara memperbarui dokumen pengetahuan, serta panduan menambahkan LangChain Tool baru ke agen **Sera**.

---

## 1. Arsitektur RAG & Alasan Memilih FAISS Lokal

### Gambaran Arsitektur

```text
backend/knowledge/*.md  (cabai.md, bayam.md, melon.md)
        │
        ▼  scripts/build_rag_index.py (MarkdownHeaderTextSplitter + RecursiveCharacterTextSplitter)
backend/rag_index/      (index.faiss, index.pkl, index_manifest.json)
        │
        ▼  FastAPI lifespan (singleton in-memory saat startup, auto-build bila belum ada)
FaissCultivationRetriever  ──implements──►  CultivationRetriever (Protocol di src/app/domain/rag.py)
                                                    │
                                                    ▼
                                    Tool `search_cultivation_guide`
                                                    │
                                                    ▼
                                  Agen AI Sera (ReAct + Hybrid HITL)
```

Komponen inti di codebase:
- **Kontrak abstrak:** `CultivationRetriever` & `CultivationChunk` di `src/app/domain/rag.py`.
- **Implementasi FAISS & Ingestion:** `FaissCultivationRetriever`, `FastEmbedEmbeddings`, `build_rag_embeddings`, `load_and_split_knowledge_documents`, `build_faiss_index` di `src/app/services/rag.py`.
- **Skrip CLI build indeks:** `scripts/build_rag_index.py`.
- **Lifecycle singleton:** Dimuat satu kali saat startup di `lifespan()` (`src/app/main.py`) dan disuntikkan ke `NativeLangChainAgentRunner`.
- **LangChain Tool Sera:** `search_cultivation_guide` di `src/app/services/agent_tools.py`.

### Mengapa Tahap Awal Menggunakan FAISS Lokal?

1. **Skala & Sifat Data:**
   Panduan budidaya (SOP) saat ini bersifat statis dan terkurasi oleh tim agronomi dengan volume kecil (puluhan hingga ratusan *chunk* teks). FAISS Lokal bekerja penuh *in-memory* dengan latensi pencarian sub-milidetik tanpa *network hop* ke database eksternal.
2. **Efisiensi Infrastruktur & Resource**
   - Tidak perlu mengganti image PostgreSQL standar ke image khusus `pgvector` maupun memelihara *extension* vektor tambahan di cluster.
   - Tidak menambah container, sidecar, atau *PersistentVolumeClaim (PVC)* baru di Kubernetes.
   - **Tanpa PyTorch (`torch`):** Embedding menggunakan **FastEmbed (ONNX Runtime)** secara lokal atau **OpenAI-compatible Embedding API** (`RAG_EMBEDDING_PROVIDER=openai`, ~0 MB RAM model lokal)
3. **Kesederhanaan CI/CD:**
   File sumber `knowledge/*.md` ikut terversi langsung di Git. Pada `Dockerfile`, skrip `python scripts/build_rag_index.py` dijalankan otomatis saat proses build image (sekaligus menyimpan cache model ONNX di `/app/.cache/fastembed`), sehingga hasil deployment bersifat deterministik, *stateless*, dan tidak membutuhkan akses internet ke HuggingFace saat pod start.

### Roadmap Migrasi ke PostgreSQL + `pgvector`

Kode Agent dan Tool **tidak bergantung langsung pada FAISS**, melainkan hanya pada kontrak `CultivationRetriever` (`src/app/domain/rag.py`). Tim sebaiknya bermigrasi dari FAISS Lokal ke **PostgreSQL + `pgvector`** apabila salah satu dari ambang batas berikut tercapai:

1. **Volume dokumen membesar:** Jumlah dokumen SOP/artikel agronomi mencapai ribuan halaman atau puluhan ribu *chunk* sehingga penyimpanan *in-memory* per pod tidak lagi efisien.
2. **Konten dinamis & multi-tenant:** Fitur berkembang sehingga petani atau koperasi dapat mengunggah, mengedit, atau menghapus SOP sendiri secara *real-time* melalui aplikasi.
3. **Filter metadata relasional kompleks:** Pencarian vektor perlu digabungkan dengan query SQL relasional (mis. `WHERE user_id = ... AND greenhouse_zone_id = ... AND active = true`).
4. **Horizontal scaling multi-replica dengan update real-time:** Backend di-scale ke banyak replika pod yang harus segera melihat perubahan indeks vektor secara serentak tanpa harus me-*rebuild* Docker image.

**Cara migrasi nantinya:**
1. Buat implementasi baru `PgVectorCultivationRetriever` yang memenuhi `CultivationRetriever` (`search()` dan `available_crops()`).
2. Ganti inisialisasi di `src/app/main.py` dari `FaissCultivationRetriever.load_or_build(settings)` menjadi `PgVectorCultivationRetriever(...)`.
3. Kode `search_cultivation_guide`, `NativeLangChainAgentRunner`, dan `agent_prompts.py` **tidak perlu diubah sama sekali**.

---

## 2. Cara Menambah atau Memperbarui Dokumen RAG

### Struktur Folder & Konvensi Nama File

Letakkan seluruh dokumen panduan budidaya di direktori `backend/knowledge/` dengan ekstensi `.md`. Nama file (tanpa `.md`) otomatis menjadi nilai metadata `crop` (huruf kecil):

```text
backend/knowledge/
├── cabai.md      -> metadata crop="cabai", source="cabai.md"
├── bayam.md      -> metadata crop="bayam", source="bayam.md"
├── melon.md      -> metadata crop="melon", source="melon.md"
└── tomat.md      -> contoh tambahan baru: crop="tomat", source="tomat.md"
```

### Template Format Markdown yang Disarankan

Pipeline ingestion memecah dokumen secara bertahap menggunakan `MarkdownHeaderTextSplitter` (`#`, `##`, `###`) lalu `RecursiveCharacterTextSplitter` (default `chunk_size=750`, `chunk_overlap=120`). Gunakan struktur heading konsisten berikut agar setiap potongan memiliki metadata `section` yang presisi:

```markdown
# Panduan Budidaya <Nama Komoditas> Greenhouse (SOP Serakarsa)

## Profil Komoditas & Lingkungan Greenhouse
Ringkasan siklus tanam (HST/HSS), media tanam ideal, pH, dan karakter iklim mikro.

## Ambang Batas Sensor per Fase Tanam

### Fase Pembibitan / Vegetatif
- Suhu udara: ... °C (batas kritis panas > ... °C)
- Kelembapan udara (RH): ... %
- Kelembapan tanah / media: ... % (pemicu irigasi < ... %)
- Intensitas cahaya: ... lux

### Fase Generatif / Panen
- Suhu udara: ... °C
- Kelembapan udara (RH): ... %
- Kelembapan tanah / media: ... %
- Intensitas cahaya: ... lux

## Aturan Rekomendasi Aksi Aktuator Relay

### Pompa Irigasi (Irrigation Pump)
- Kondisi pemicu: ...
- Rekomendasi aksi: Nyalakan (`ON`) selama ... detik (... menit).
- Batas pengaman: ...

### Kipas Ventilasi (Exhaust / Circulation Fan)
...

### Mist Maker / Pengabut (Humidifier)
...

### Grow Light (Lampu Tumbuh LED)
...

## Penanganan Anomali Umum

### Stres Panas (Heat Stress)
...

### Kelembapan Berlebih & Risiko Jamur
...

### Kekeringan Media Tanam
...
```

### Membangun Ulang Indeks FAISS

Setelah menambah atau mengubah file `.md` di `backend/knowledge/`, jalankan perintah berikut dari direktori `backend/`:

```bash
# Menggunakan FastEmbed ONNX lokal (default di .env)
python scripts/build_rag_index.py

# Sekalian menjalankan uji kueri cepat
python scripts/build_rag_index.py --test-query "suhu ideal tomat fase buah" --crop tomat
```

Jika ingin menggunakan Embedding API eksternal (0 MB RAM model lokal di container `512Mi`), atur variabel berikut di `.env` sebelum menjalankan skrip & server:

```env
RAG_EMBEDDING_PROVIDER=openai
RAG_EMBEDDING_API_KEY=sk-...
RAG_EMBEDDING_BASE_URL=https://api.openai.com/v1
RAG_EMBEDDING_MODEL=text-embedding-3-small
```

> **Catatan:** Pastikan provider & model embedding yang dipakai saat *build index* sama dengan yang dipakai saat *runtime*, karena dimensi vektor harus identik. Bila `rag_index/index.faiss` belum ada saat server menyala, FastAPI `lifespan` otomatis mem-build indeks sebagai fallback.

---

## 3. Cara Menambahkan LangChain Tool Baru ke Agen Sera

Seluruh tool Sera berada di `src/app/services/agent_tools.py` dan dipanggil langsung ke service native FastAPI (tanpa HTTP internal).

### Langkah 1 — Tentukan Jenis Tool (Read-Only vs Mutasi/HITL)
- **Read-Only** (membaca sensor, mencari SOP, cek profil/jadwal): boleh langsung mengeksekusi dan mengembalikan string hasil.
- **Mutasi / Aksi Kritis** (mengubah relay, jadwal, profil, password, notifikasi, atau data user): **WAJIB** menggunakan pola **Hybrid Human-in-the-Loop (HITL)** melalui helper `_propose(...)` dan `NativeAgentActionExecutor`.

### Langkah 2 — Buat Skema Input Pydantic
Tambahkan class `BaseModel` di `src/app/services/agent_tools.py` dengan deskripsi field yang jelas (deskripsi ini dibaca langsung oleh LLM DeepSeek):

```python
class ExampleSensorHistoryInput(BaseModel):
    """Input untuk membaca ringkasan histori sensor."""

    device_id: str = Field(..., description="UUID perangkat IoT.")
    hours: int = Field(default=24, ge=1, le=168, description="Rentang jam terakhir.")
```

### Langkah 3 — Daftarkan Fungsi `@tool` di `build_sera_tools()`

- **Contoh Tool Read-Only:**
  ```python
  @tool("tool_example_read", args_schema=ExampleSensorHistoryInput)
  async def example_read(device_id: str, hours: int = 24) -> str:
      """Deskripsi singkat kapan Sera harus memanggil tool ini."""
      async with services_scope() as svc:
          ...
      return "HASIL: ..."
  ```
- **Contoh Tool Mutasi dengan Human-in-the-Loop (HITL):**
  1. Di `build_sera_tools()`, panggil `await _propose(tool_name, summary, args)` agar aksi ditahan di Redis (`PendingApprovalRecord`) dan memancarkan event SSE `approval_required`:
     ```python
     @tool("tool_example_action", args_schema=ExampleActionInput)
     async def example_action(device_id: str, target: str) -> str:
         """Mengajukan aksi kritis (memerlukan persetujuan manusia)."""
         summary = f"Menjalankan aksi {target} pada perangkat {device_id}"
         return await _propose("tool_example_action", summary, {"device_id": device_id, "target": target})
     ```
  2. Di `NativeAgentActionExecutor._dispatch(...)`, tambahkan cabang `if tool_name == "tool_example_action":` untuk mengeksekusi aksi asli ke service FastAPI **hanya setelah** user menyetujui lewat tombol UI (`POST /api/agent/chat/approval/{approval_id}`) atau konfirmasi chat pada giliran berikutnya (`tool_confirm_pending_action`).
  3. Tambahkan fungsi tool baru tersebut ke list `tools` di akhir `build_sera_tools()` (atau ke blok `if actor.role == RoleUsers.ADMIN:` jika khusus admin).

### Langkah 4 — Perbarui System Prompt & Label UI Web
1. Bila tool membutuhkan aturan khusus (mis. wajib dipanggil sebelum aksi tertentu), tambahkan panduannya di `src/app/services/agent_prompts.py`.
2. Tambahkan label bahasa Indonesia yang ramah pada objek `TOOLS` di `index.html` agar chip status tool di halaman web chat tampil rapi.
3. Tambahkan unit test di `tests/test_agent_tools.py` (dan `tests/test_rag.py` bila terkait RAG), lalu jalankan `ruff check src tests alembic`, `mypy src`, dan `pytest`.

---

## 4. Cara Pengujian Lokal & Verifikasi

### 4.1. Uji Skrip Ingestion & Query Retriever via CLI

```bash
cd backend

# 1. Build indeks FAISS dari knowledge/*.md + uji kueri langsung
python scripts/build_rag_index.py \
  --test-query "kelembapan tanah melon fase pematangan dan aturan pompa" \
  --crop melon

# 2. Verifikasi file output indeks
ls -la rag_index/
# Output diharapkan: index.faiss, index.pkl, index_manifest.json
```

### 4.2. Verifikasi Retriever via Python Interaktif

```bash
python -c '
import asyncio
from app.config import get_settings
from app.services.rag import FaissCultivationRetriever

async def main():
    retriever = FaissCultivationRetriever.load_or_build(get_settings())
    print("Komoditas:", retriever.available_crops())
    for c in await retriever.search("bayam layu media kering", crop="bayam", top_k=2):
        print(f"- [{c.source} | {c.section}] score={c.score:.4f}")
        print(c.content[:220], "\n")

asyncio.run(main())
'
```

### 4.3. Jalankan Unit & Integration Tests

```bash
# Test khusus modul RAG & tool Sera
pytest tests/test_rag.py tests/test_agent_tools.py tests/test_agent_chat.py -v

# Full quality gate sesuai CLAUDE.md
ruff format --check src tests alembic
ruff check src tests alembic
mypy src
pytest -v
```

### 4.4. Contoh Prompt Uji End-to-End ke Agen Sera

Setelah server berjalan (`uvicorn app.main:app --reload --port 8000`), buka halaman web **`http://localhost:8000/`**, login, lalu coba prompt berikut:

1. **Pertanyaan SOP langsung (Read-only RAG):**
   > *"Berapa suhu dan kelembapan tanah ideal untuk budidaya melon pada fase pematangan buah?"*
   - Ekspektasi: Sera memanggil `search_cultivation_guide(query=..., crop="melon")` lalu menjawab suhu 26–31 °C siang / 18–21 °C malam, RH 50–65 %, dan kelembapan media 45–60 % (deficit irrigation).
2. **Kombinasi Sensor Aktual + SOP + Rekomendasi HITL:**
   > *"Cek sensor greenhouse cabai saya sekarang. Kalau terlalu panas atau kering menurut SOP, tolong siapkan aksi relay yang tepat."*
   - Ekspektasi: Sera memanggil `tool_get_my_devices` → `tool_get_sensors` → `tool_get_relay_status` → `search_cultivation_guide(..., crop="cabai")` → membandingkan angka sensor terhadap ambang batas SOP → memanggil `tool_control_relay` yang memunculkan **kartu persetujuan HITL** beserta kutipan ambang batas SOP dan durasi anjuran sebelum dieksekusi.
3. **Penanganan Anomali:**
   > *"Kelembapan udara di greenhouse bayam saya naik ke 88% dan pagi ini berkabut, apa yang harus dilakukan menurut SOP?"*
   - Ekspektasi: Sera merujuk `bayam.md` bagian *Kelembapan Berlebih & Risiko Jamur*, menyarankan mematikan *mist maker* dan menyalakan kipas ventilasi 30 menit (1800 detik) dengan meminta konfirmasi terlebih dahulu bila ingin dijalankan langsung.
