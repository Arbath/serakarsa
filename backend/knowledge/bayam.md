# Panduan Budidaya Bayam Greenhouse (SOP Serakarsa)

## Profil Komoditas & Lingkungan Greenhouse

Bayam (*Amaranthus tricolor*) adalah tanaman sayuran daun berumur pendek yang tumbuh sangat cepat di lingkungan greenhouse dengan kelembapan media stabil dan pencahayaan merata. Bayam dapat dibudidayakan pada bedengan media ringan maupun sistem *raised bed* / hidroponik substrat cocopeat-perlite.

- Lama siklus tanam: 25–30 hari sejak semai (HSS) hingga panen penuh.
- Media tanam ideal: gembur, kaya nitrogen organik, pH 6,0–7,0, serta kelembapan seragam tanpa genangan.
- Karakteristik iklim mikro: menyukai suhu hangat moderat, toleran terhadap kelembapan lebih tinggi dibanding cabai/melon, namun sangat cepat layu jika media kering dan mudah terserang rebah semai (*damping-off*) jika terlalu lembap dan gelap.

## Ambang Batas Sensor per Fase Tanam

### Fase Perkecambahan & Semai (0–7 HSS)
- Suhu udara: 24–28 °C (batas kritis panas > 32 °C, batas dingin < 18 °C).
- Kelembapan udara (RH): 70–80 % (waspada jamur *Pythium* > 88 %, terlalu kering < 60 %).
- Kelembapan tanah / media: 70–80 % (pemicu irigasi < 65 %, batas jenuh > 88 %).
- Intensitas cahaya: 6.000–12.000 lux (cahaya sedang agar kecambah tidak terbakar).

### Fase Pertumbuhan Daun Aktif / Vegetatif (8–21 HSS)
- Suhu udara: 22–28 °C (suhu > 31 °C memicu pertumbuhan batang keras dan *bolting*/berbunga dini).
- Kelembapan udara (RH): 60–75 % (waspada embun bulu / *downy mildew* > 85 %, terlalu kering < 50 %).
- Kelembapan tanah / media: 65–80 % (pemicu irigasi < 60 %, batas jenuh > 88 %).
- Intensitas cahaya: 15.000–25.000 lux (fotoperiode 10–12 jam/hari agar daun lebar, renyah, dan hijau pekat).

### Fase Pra-Panen & Panen (22–30 HSS)
- Suhu udara: 21–27 °C (jaga tetap sejuk menjelang panen agar daun segar dan tidak cepat layu).
- Kelembapan udara (RH): 60–70 % (hindari RH > 82 % untuk mencegah bercak daun sebelum panen).
- Kelembapan tanah / media: 60–75 % (pemicu irigasi < 58 %, hindari penyiraman 6 jam tepat sebelum panen agar hasil panen bersih dan tahan simpan).
- Intensitas cahaya: 15.000–22.000 lux.

## Aturan Rekomendasi Aksi Aktuator Relay

Setiap aksi pengubahan status atau jadwal relay wajib melalui konfirmasi **Human-in-the-Loop (HITL)** oleh pengguna dengan mencantumkan perbandingan angka sensor aktual terhadap SOP ini.

### Pompa Irigasi (Irrigation Pump)
- Kondisi pemicu (Fase Semai): kelembapan tanah < 65 %.
- Kondisi pemicu (Fase Vegetatif): kelembapan tanah < 60 %.
- Kondisi pemicu (Fase Pra-Panen): kelembapan tanah < 58 %.
- Rekomendasi aksi: Nyalakan relay pompa irigasi (`ON`) selama **120–180 detik (2–3 menit)** menggunakan penyiraman halus agar bibit bayam tidak rebah.
- Batas pengaman: Jangan menyalakan pompa jika kelembapan tanah ≥ 82 % untuk mencegah rebah semai (*damping-off*).
- Jadwal rutin yang disarankan: Pukul 06:30 WIB (durasi 150 detik) dan 15:30 WIB (durasi 120 detik).

### Kipas Ventilasi (Exhaust / Circulation Fan)
- Kondisi pemicu panas: suhu udara > 29 °C.
- Kondisi pemicu lembap: kelembapan udara > 82 %.
- Rekomendasi aksi: Nyalakan relay kipas ventilasi (`ON`) selama **900–1200 detik (15–20 menit)** hingga suhu kembali ≤ 27 °C dan RH ≤ 75 %.
- Catatan khusus: Pastikan aliran angin tidak terlalu kencang langsung menghantam bibit umur < 10 HSS.

### Mist Maker / Pengabut (Humidifier)
- Kondisi pemicu: suhu udara > 30 °C dan kelembapan udara < 55 %.
- Rekomendasi aksi: Nyalakan relay *mist maker* (`ON`) selama **90–150 detik (1,5–2,5 menit)** untuk menurunkan suhu daun dan menjaga turgor bayam.
- Batas pengaman: Jangan mengaktifkan *mist maker* apabila RH ≥ 78 % atau pada malam hari (setelah pukul 17:00 WIB).

### Grow Light (Lampu Tumbuh LED)
- Kondisi pemicu: intensitas cahaya < 10.000 lux pada fase vegetatif/pra-panen di jam siang (08:00–16:00 WIB), karena kurang cahaya membuat batang bayam memanjang kurus (*etiolasi*).
- Rekomendasi aksi: Nyalakan relay *grow light* (`ON`) selama **3600–7200 detik (1–2 jam)** sampai cahaya alami mencukupi.
- Batas pengaman: Total durasi pencahayaan harian tidak melebihi 14 jam untuk mencegah *bolting* (berbunga dini).

## Penanganan Anomali Umum

### Stres Panas (Heat Stress & Bolting)
- Gejala & pemicu: Suhu > 31 °C berkepanjangan menyebabkan daun bayam lemas di siang hari dan cepat membentuk bunga sehingga rasa menjadi pahit.
- Tindakan SOP:
  1. Rekomendasikan menyalakan kipas ventilasi (`ON`, 1200 detik / 20 menit).
  2. Jika RH < 58 %, usulkan menyalakan *mist maker* (`ON`, 120 detik) untuk pendinginan cepat.
  3. Periksa kelembapan tanah; bila < 62 %, rekomendasikan irigasi ringan 120 detik.

### Kelembapan Berlebih & Risiko Jamur (Damping-Off / Karat Putih)
- Gejala & pemicu: RH > 85 % dan media terlalu basah (> 85 %) memicu jamur *Pythium* dan karat putih (*Albugo*).
- Tindakan SOP:
  1. Matikan *mist maker* (`OFF`) dan tunda pompa irigasi.
  2. Nyalakan kipas ventilasi (`ON`, 1800 detik / 30 menit) untuk menurunkan kelembapan dan mengeringkan tajuk daun.
  3. Bila cahaya < 10.000 lux saat mendung, tambahkan *grow light* (`ON`, 3600 detik) untuk membantu penguapan alami.

### Kekeringan Media Tanam
- Gejala & pemicu: Kelembapan tanah < 50 %; bayam memiliki perakaran dangkal sehingga sangat cepat layu permanen bila kering.
- Tindakan SOP:
  1. Segera rekomendasikan menyalakan pompa irigasi (`ON`, 180 detik / 3 menit).
  2. Jika suhu saat itu > 29 °C, sertakan pengabutan *mist maker* 90 detik agar daun cepat pulih.
  3. Pantau ulang kelembapan tanah 10 menit kemudian hingga kembali di kisaran 65–75 %.
