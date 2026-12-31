# Panduan Budidaya Cabai Greenhouse (SOP Serakarsa)

## Profil Komoditas & Lingkungan Greenhouse

Cabai (*Capsicum annuum* / *Capsicum frutescens*) merupakan komoditas hortikultura bernilai tinggi yang sensitif terhadap fluktuasi suhu ekstrem, kelembapan udara tinggi, dan ketidakteraturan penyiraman. Pada sistem greenhouse Serakarsa, cabai dibudidayakan menggunakan polybag atau cocopeat-sekam bakar dengan irigasi tetes (*drip irrigation*) dan ventilasi aktif.

- Lama siklus tanam: 90–120 hari sejak pindah tanam (HST), panen bertahap mulai 70–75 HST.
- Media tanam ideal: campuran cocopeat, sekam bakar, dan kompos (pH 6,0–6,8) dengan drainase baik agar akar tidak tergenang.
- Kebutuhan iklim mikro: hangat di siang hari, sejuk di malam hari, sirkulasi udara lancar untuk menekan serangan jamur *Colletotrichum* (antraknosa) dan *Phytophthora*.

## Ambang Batas Sensor per Fase Tanam

### Fase Pembibitan (0–21 HSS)
- Suhu udara: 24–28 °C (batas kritis panas > 32 °C, batas dingin < 20 °C).
- Kelembapan udara (RH): 65–75 % (waspada jamur > 85 %, terlalu kering < 55 %).
- Kelembapan tanah / media: 65–75 % (pemicu irigasi < 60 %, batas jenuh > 85 %).
- Intensitas cahaya: 8.000–15.000 lux (hindari paparan terik langsung > 25.000 lux).

### Fase Vegetatif (1–35 HST)
- Suhu udara: 25–30 °C (batas kritis panas > 33 °C, batas dingin < 20 °C).
- Kelembapan udara (RH): 60–70 % (waspada jamur > 80 %, terlalu kering < 50 %).
- Kelembapan tanah / media: 60–75 % (pemicu irigasi < 55 %, batas jenuh > 82 %).
- Intensitas cahaya: 20.000–35.000 lux (fotoperiode efektif 10–12 jam/hari).

### Fase Generatif — Pembungaan & Pembuahan (36–120 HST)
- Suhu udara: 24–29 °C siang dan 18–22 °C malam (suhu > 33 °C menyebabkan kerontokan bunga dan kegagalan polinasi).
- Kelembapan udara (RH): 55–65 % (RH > 80 % memicu busuk buah antraknosa; RH < 45 % mengganggu penyerbukan).
- Kelembapan tanah / media: 55–70 % (pemicu irigasi < 50 %, batas jenuh > 80 % karena akar cabai rentan busuk layu).
- Intensitas cahaya: 25.000–45.000 lux (suplemen *grow light* diperlukan bila cahaya siang < 15.000 lux selama > 3 jam berturut-turut).

## Aturan Rekomendasi Aksi Aktuator Relay

Semua perintah pengaktifan atau penjadwalan aktuator relay di bawah ini bersifat **rekomendasi kritis** dan **wajib mendapat persetujuan Human-in-the-Loop (HITL)** dari petani sebelum dieksekusi oleh agen Sera.

### Pompa Irigasi (Irrigation Pump)
- Kondisi pemicu (Fase Vegetatif): kelembapan tanah < 55 %.
- Kondisi pemicu (Fase Generatif): kelembapan tanah < 50 %.
- Rekomendasi aksi: Nyalakan relay pompa irigasi (`ON`) selama **180–300 detik (3–5 menit)** per sesi, kemudian evaluasi ulang pembacaan kelembapan tanah setelah 15 menit.
- Batas pengaman: Jangan menyalakan pompa jika kelembapan tanah sudah ≥ 75 % untuk mencegah *root rot*.
- Jadwal rutin yang disarankan: Pukul 07:00 WIB (durasi 240 detik) dan 16:00 WIB (durasi 180 detik) pada hari cerah.

### Kipas Ventilasi (Exhaust / Circulation Fan)
- Kondisi pemicu panas: suhu udara > 31 °C (vegetatif) atau > 30 °C (generatif).
- Kondisi pemicu lembap: kelembapan udara > 78 %.
- Rekomendasi aksi: Nyalakan relay kipas ventilasi (`ON`) selama **900–1800 detik (15–30 menit)** hingga suhu turun ke ≤ 29 °C dan RH ≤ 70 %.
- Catatan khusus: Kipas sangat dianjurkan menyala 10–15 menit setelah penyiraman sore agar permukaan daun kering sebelum malam.

### Mist Maker / Pengabut (Humidifier)
- Kondisi pemicu: suhu udara > 32 °C disertai kelembapan udara < 50 %.
- Rekomendasi aksi: Nyalakan relay *mist maker* (`ON`) secara singkat selama **60–120 detik (1–2 menit)**, idealnya dikombinasikan dengan kipas ventilasi.
- Batas pengaman: **Dilarang** menyalakan *mist maker* saat RH ≥ 70 % atau setelah pukul 16:30 WIB karena kelembapan malam berlebih memicu antraknosa dan bercak daun *Cercospora*.

### Grow Light (Lampu Tumbuh LED)
- Kondisi pemicu: intensitas cahaya < 12.000 lux (vegetatif) atau < 15.000 lux (generatif) pada rentang pukul 08:00–15:00 WIB (cuaca mendung pekat).
- Rekomendasi aksi: Nyalakan relay *grow light* (`ON`) selama **3600–7200 detik (1–2 jam)** untuk menjaga laju fotosintesis.
- Batas pengaman: Matikan *grow light* di malam hari (20:00–05:00 WIB) agar tanaman cabai tetap mendapat fase gelap untuk respirasi dan pembentukan bunga.

## Penanganan Anomali Umum

### Stres Panas (Heat Stress)
- Gejala & pemicu: Suhu greenhouse bertahan > 33 °C selama > 1 jam, daun mulai menggulung ke atas, bunga rontok.
- Tindakan SOP:
  1. Rekomendasikan menyalakan kipas ventilasi (`ON`, 1800 detik / 30 menit).
  2. Jika RH < 50 %, tambahkan pengabutan *mist maker* singkat (`ON`, 90 detik) untuk pendinginan evaporatif.
  3. Periksa kelembapan tanah; bila < 55 %, usulkan irigasi pendek 180 detik.

### Kelembapan Berlebih & Risiko Jamur
- Gejala & pemicu: RH > 80 % berkepanjangan (terutama pagi/malam), kondensasi air pada tajuk daun.
- Tindakan SOP:
  1. Rekomendasikan mematikan *mist maker* (`OFF`) segera jika sedang aktif.
  2. Nyalakan kipas ventilasi (`ON`, 1800 detik / 30 menit) untuk membuang udara jenuh.
  3. Tunda jadwal penyiraman sore apabila kelembapan tanah masih ≥ 60 %.

### Kekeringan Media Tanam
- Gejala & pemicu: Kelembapan tanah turun drastis < 45 % akibat pompa tidak berjalan atau cuaca panas ekstrem.
- Tindakan SOP:
  1. Rekomendasikan penyiraman bertahap (jangan sekaligus membanjiri media): nyalakan pompa irigasi (`ON`, 240 detik), tunggu 15 menit, lalu cek ulang sensor kelembapan tanah.
  2. Jika masih < 55 %, usulkan sesi kedua selama 180 detik.
