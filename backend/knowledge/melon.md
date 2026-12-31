# Panduan Budidaya Melon Greenhouse (SOP Serakarsa)

## Profil Komoditas & Lingkungan Greenhouse

Melon (*Cucumis melo*) varietas premium greenhouse (seperti Golden, Inthanon, atau Japanese Musk) dibudidayakan secara vertikal (*single stem*) menggunakan polybag cocopeat dengan sistem fertigasi tetes presisi. Kualitas rasa (kadar kemanisan Brix ≥ 13) dan pola jaring (*netting*) kulit buah sangat ditentukan oleh kestabilan suhu, intensitas cahaya tinggi, serta pengendalian kelembapan udara dan air pada fase pematangan.

- Lama siklus tanam: 70–85 hari sejak pindah tanam (HST).
- Media tanam ideal: cocopeat tercuci (EC rendah) atau cocopeat + sekam bakar (pH 6,0–6,5).
- Kebutuhan iklim mikro: cahaya matahari tinggi, selisih suhu siang-malam yang baik saat pematangan buah, dan RH terkendali ketat untuk mencegah embun tepung (*powdery mildew*) serta buah pecah (*cracking*).

## Ambang Batas Sensor per Fase Tanam

### Fase Vegetatif (1–25 HST)
- Suhu udara: 26–30 °C siang, 20–23 °C malam (batas kritis panas > 34 °C, batas dingin < 18 °C).
- Kelembapan udara (RH): 65–75 % (waspada jamur > 82 %, terlalu kering < 55 %).
- Kelembapan tanah / media: 65–78 % (pemicu irigasi < 60 %, batas jenuh > 85 %).
- Intensitas cahaya: 25.000–40.000 lux.

### Fase Pembungaan, Polinasi & Pembesaran Buah (26–55 HST)
- Suhu udara: 25–30 °C siang, 19–22 °C malam (suhu > 34 °C menurunkan viabilitas serbuk sari dan ukuran buah).
- Kelembapan udara (RH): 60–70 % (RH > 80 % menghambat pelepasan polen dan memicu *downy mildew*).
- Kelembapan tanah / media: 65–75 % (pemicu irigasi < 60 % — kekurangan air pada fase pembesaran menyebabkan buah kecil dan *netting* kasar; perubahan mendadak dari kering ke sangat basah memicu buah pecah).
- Intensitas cahaya: 30.000–50.000 lux (kebutuhan cahaya tinggi untuk ekspansi buah).

### Fase Pembentukan Jaring (Netting) & Pematangan / Brix (56–80 HST)
- Suhu udara: 26–31 °C siang dan 18–21 °C malam (selisih suhu siang-malam 8–10 °C meningkatkan akumulasi gula/Brix).
- Kelembapan udara (RH): 50–65 % (RH rendah-sedang mempercantik *netting* dan mencegah jamur embun tepung; waspada > 75 %).
- Kelembapan tanah / media: 45–60 % (pemicu irigasi < 42 % — dilakukan pengurangan air terkontrol / *deficit irrigation* menjelang panen agar Brix naik maksimal dan buah tidak pecah).
- Intensitas cahaya: 35.000–55.000 lux (cahaya tinggi wajib untuk sintesis gula).

## Aturan Rekomendasi Aksi Aktuator Relay

Setiap usulan menyalakan/mematikan relay maupun mengubah jadwal oleh agen Sera **wajib meminta konfirmasi Human-in-the-Loop (HITL)** terlebih dahulu disertai rujukan ambang batas SOP fase tanam melon.

### Pompa Irigasi / Fertigasi (Irrigation Pump)
- Kondisi pemicu (Fase Vegetatif & Pembesaran Buah): kelembapan tanah < 60 %.
- Kondisi pemicu (Fase Pematangan / Brix): kelembapan tanah < 42 %.
- Rekomendasi aksi (Vegetatif & Pembesaran): Nyalakan relay pompa irigasi (`ON`) selama **240–360 detik (4–6 menit)** untuk menjaga kestabilan air tanpa fluktuasi ekstrem.
- Rekomendasi aksi (Fase Pematangan): Nyalakan relay pompa irigasi (`ON`) singkat selama **120–180 detik (2–3 menit)** agar kadar air media tetap di kisaran 45–55 %.
- Batas pengaman: Pada fase pematangan (56–80 HST), **dilarang** menyiram berlebihan jika kelembapan tanah sudah ≥ 60 % karena berisiko membuat buah pecah (*cracking*) dan menurunkan rasa manis.
- Jadwal rutin yang disarankan (Pembesaran Buah): Pukul 07:00 WIB (240 detik), 11:30 WIB (180 detik), dan 15:30 WIB (180 detik).

### Kipas Ventilasi (Exhaust / Circulation Fan)
- Kondisi pemicu panas: suhu udara > 32 °C (vegetatif/pembesaran) atau > 33 °C (pematangan).
- Kondisi pemicu lembap: kelembapan udara > 75 % (pematangan) atau > 80 % (vegetatif/pembesaran).
- Rekomendasi aksi: Nyalakan relay kipas ventilasi (`ON`) selama **1200–1800 detik (20–30 menit)** untuk menjaga sirkulasi udara dan mencegah embun tepung (*powdery mildew*).

### Mist Maker / Pengabut (Humidifier)
- Kondisi pemicu: suhu udara > 33 °C disertai kelembapan udara < 50 % pada fase vegetatif atau awal pembesaran buah.
- Rekomendasi aksi: Nyalakan relay *mist maker* (`ON`) singkat selama **60–120 detik (1–2 menit)** dibarengi kipas ventilasi.
- Batas pengaman: **Hindari penggunaan mist maker pada fase pematangan (56–80 HST)** atau saat RH ≥ 68 %, karena uap air pada permukaan buah dapat merusak pola *netting* dan memicu busuk batang berlendir (*gummy stem blight*).

### Grow Light (Lampu Tumbuh LED)
- Kondisi pemicu: intensitas cahaya < 18.000 lux (vegetatif) atau < 22.000 lux (pembesaran & pematangan) pada pukul 08:00–15:30 WIB akibat hujan/mendung panjang.
- Rekomendasi aksi: Nyalakan relay *grow light* (`ON`) selama **3600–10800 detik (1–3 jam)** untuk mempertahankan laju fotosintesis dan kadar kemanisan buah.
- Batas pengaman: Matikan *grow light* pada malam hari agar suhu malam bisa turun optimal untuk pembentukan Brix.

## Penanganan Anomali Umum

### Stres Panas (Heat Stress)
- Gejala & pemicu: Suhu greenhouse > 34 °C memicu layu siang, penurunan kualitas polinasi, dan terhambatnya pengisian buah.
- Tindakan SOP:
  1. Rekomendasikan menyalakan kipas ventilasi (`ON`, 1800 detik / 30 menit).
  2. Pada fase vegetatif/pembesaran dengan RH < 50 %, tambahkan *mist maker* singkat (`ON`, 90 detik).
  3. Pastikan kelembapan media tidak di bawah 60 % (pada fase pembesaran); bila kurang, jadwalkan irigasi 240 detik.

### Kelembapan Berlebih & Risiko Jamur (Powdery Mildew / Downy Mildew)
- Gejala & pemicu: RH > 80 % (atau > 75 % saat pematangan) memicu bercak putih tepung pada daun tua dan mempercepat kebusukan pangkal buah.
- Tindakan SOP:
  1. Matikan *mist maker* (`OFF`) segera.
  2. Nyalakan kipas ventilasi (`ON`, 1800 detik / 30 menit) untuk menurunkan kelembapan dan meningkatkan sirkulasi di sekitar tajuk bawah.
  3. Evaluasi jadwal penyiraman sore agar tidak meninggalkan kelembapan tinggi menjelang malam.

### Kekeringan Media Tanam & Risiko Buah Pecah
- Gejala & pemicu: Kelembapan media jatuh < 40 % saat pembesaran buah; penyiraman mendadak dalam volume besar setelah kering ekstrem dapat menyebabkan kulit melon retak (*cracking*).
- Tindakan SOP:
  1. Lakukan pemulihan bertahap (*pulse irrigation*): nyalakan pompa irigasi (`ON`, 120 detik), jeda 20 menit, lalu ulangi 120 detik bila media masih < 55 %.
  2. Pantau kestabilan sensor kelembapan tanah agar kembali berada pada rentang aman tanpa lonjakan mendadak.
