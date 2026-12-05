# SpoolLedger — Kebijakan Privasi

**Pembaruan Terakhir:** 2026-12-03 · **ID Paket:** `io.appfactory.spoolledger`

> **Bahasa:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | [日本語](PRIVACY_POLICY.ja.md) | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | Bahasa Indonesia | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. Penyimpanan Lokal Terlebih Dahulu
Inventaris gulungan filamen, pengurangan cetak, log pengeringan, dan kutipan biaya disimpan secara lokal di perangkat Anda dalam database Room offline.

## 2. Tanpa Iklan & Tanpa Pelacak
SpoolLedger **tidak mengandung SDK iklan**, **analitik perilaku**, atau **pustaka pelacakan maupun penjualan data**.

## 3. Mode Offline Open-Source (Varian `foss`)
Build `foss` menyatakan **nol izin `INTERNET`** dan tanpa Google Play Services atau Firebase. Pada varian `foss` (serta mode fallback offline varian `play`), seluruh inventaris dan heuristik penasihat AI berjalan 100% di perangkat Anda.

## 4. Sinkronisasi Cloud Opsional & Penasihat AI (`play`)
Masuk akun bersifat opsional. Jika Anda memilih masuk dengan Google atau Email pada build Google Play, data Anda disinkronkan ke ruang cloud terisolasi (`spool-ledger`). Anda dapat keluar atau menghapus akun cloud secara permanen kapan saja dari **Setelan**.

Saat Anda menjalankan **Penasihat Cetak AI** di versi Google Play, SpoolLedger mengirimkan ringkasan kutipan cetak (nama pekerjaan, material, metrik gram/biaya/margin, dan pertanyaan opsional) ke **Google Gemini** melalui **Firebase AI Logic** untuk menghasilkan rekomendasi (otomatis kembali ke perangkat saat offline).

## 5. Portabilitas & Kontrol Data
Ekspor atau impor brankas Anda sebagai JSON atau CSV dari **Setelan**, bersihkan cache PDF sementara, atau hapus akun langsung dari dalam aplikasi.

## 6. Penafian Perkiraan
Kutipan biaya, perhitungan panjang, dan saran pengeringan bersifat perkiraan informatif. Selalu periksa suhu nozzle/bed, berat gulungan, dan harga sebelum produksi komersial.
