# SpoolLedger

> **Brankas gulungan filamen 3D offline, kalkulator fisika meter & penawar biaya cetak — tanpa iklan, tanpa wajib daftar.**

> **Bahasa:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | Bahasa Indonesia | [Türkçe](README.tr.md) | [العربية](README.ar.md)

**SpoolLedger** (`io.appfactory.spoolledger`) adalah aplikasi Android offline untuk hobiis cetak 3D, maker, dan print farm yang menyediakan pelacakan inventaris filamen, konversi gram-ke-meter, dan kalkulator harga cetak FDM/resin.

## Fitur & Paket

### Fitur Gratis (100% Offline, Tanpa Iklan)
- **Brankas Gulungan Tanpa Batas**: catat merek, material (PLA, PETG, ABS, TPU, ASA), warna, suhu nozzle/bed, dan sisa berat.
- **Kalkulator Meter Kurangi Tara**: konversi berat bersih ke sisa meter dan perkiraan waktu cetak.
- **Kalkulator Biaya & Listrik**: hitung biaya material, tarif listrik kWh, durasi, dan cadangan kegagalan.
- **Pengurangan Gram Otomatis**: kurangi stok gulungan aktif setiap kali menyelesaikan cetak.
- **Ekspor/Impor JSON & CSV**: cadangkan dan pulihkan data secara lokal.
- **Widget Layar Utama**: pantau gulungan menipis dan kutipan terakhir.

### Fitur Bengkel Pro
- **Pembuat Kutipan Komersial**: penyusutan mesin per jam, tenaga kerja, sisipan perangkat keras, biaya platform, dan margin laba.
- **Alokasi Multi-Gulungan**: kelola pekerjaan multiwarna.
- **Matriks Harga Volume Batch**: harga bertingkat untuk pesanan massal.
- **Log Kelembapan & Pengeringan**: pantau bahan peka lembap (Nilon, PETG, TPU).
- **Faktur PDF & Markdown Bermerek**: ekspor profesional offline.
- **Penasihat AI Harga Cetak**: saran margin dan penggantian material.

## Privasi & Arsitektur Dual-Flavor
- **`foss`**: 100% open-source, tanpa izin internet, tanpa pelacak, tanpa GMS atau Firebase.
- **`play`**: opsional masuk Google/Email dan sinkronisasi cloud terisolasi.

## Bangun dari Kode Sumber
Memerlukan JDK 17 dan Android SDK (API 35):
```bash
./gradlew assembleFossDebug
```
Berlisensi MIT ([LICENSE](../../LICENSE)).
