# SpoolLedger

> **Çevrimdışı 3B filament makara kasası, metre fizik hesaplayıcısı ve baskı maliyet teklif aracı — reklamsız, zorunlu kayıt yok.**

> **Diller:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | Türkçe | [العربية](README.ar.md)

**SpoolLedger** (`io.appfactory.spoolledger`), 3B baskı hobicileri, üreticiler ve baskı çiftlikleri için geliştirilmiş çevrimdışı öncelikli bir Android uygulamasıdır; hassas makara envanter takibi, gramdan metreye dönüşüm ve FDM/reçine baskı maliyet teklifi sunar.

## Özellikler ve Paketler

### Ücretsiz Özellikler (%100 Çevrimdışı, Sıfır Reklam)
- **Sınırsız Makara Kasası**: marka, malzeme (PLA, PETG, ABS, TPU, ASA), renk örneği, nozul/tabla sıcaklıkları ve kalan ağırlık.
- **Dara Düşen Metre Hesaplayıcı**: net makara ağırlığını kalan metre ve baskı saatine dönüştürür.
- **Baskı Maliyeti ve Elektrik Hesaplayıcı**: gram tüketimi, kWh tarifesi, süre ve fire payına göre gerçek maliyet.
- **Otomatik Gram Düşümü**: tamamlanan baskıları kaydederek aktif makaradan anında düşün.
- **JSON/CSV Dışa & İçe Aktarma**: yerel yedekleme ve geri yükleme.
- **Ana Ekran Widget'ı**: azalan makaraları ve son teklifinizi takip edin.

### Pro Atölye Özellikleri
- **Ticari Teklif Oluşturucu**: yazıcı amortismanı, işçilik, ek parçalar, pazaryeri ücretleri ve kâr marjı.
- **Çoklu Makara Dağılımı**: çok malzemeli baskıları yönetin.
- **Toplu Hacim Fiyat Matrisi**: toplu siparişler için kademeli indirimler.
- **Nem & Kurutma Günlükleri**: neme duyarlı filamentleri (Naylon, PETG, TPU) izleyin.
- **Markalı PDF & Markdown Teklifler**: profesyonel müşteri faturaları.
- **YZ Baskı Fiyat Danışmanı**: akıllı marj ve malzeme önerileri.

## Gizlilik ve Çift Sürüm Mimarisi
- **`foss`**: %100 açık kaynak, sıfır internet izni, sıfır izleyici, GMS veya Firebase yok.
- **`play`**: isteğe bağlı Google/E-posta girişi ve izole bulut senkronizasyonu.

## Kaynaktan Derleme
JDK 17 ve Android SDK (API 35) gerektirir:
```bash
./gradlew assembleFossDebug
```
MIT Lisansı altında dağıtılmaktadır ([LICENSE](../../LICENSE)).
