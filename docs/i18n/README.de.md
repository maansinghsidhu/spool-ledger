# SpoolLedger

> **Offline-First 3D-Filamentspulen-Tresor, Meter-Physikrechner & Druckkosten-Kalkulator — keine Werbung, kein Anmeldezwang.**

> **Sprachen:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | Deutsch | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

**SpoolLedger** (`io.appfactory.spoolledger`) ist eine Offline-Android-App für 3D-Druck-Maker und Druckfarmen zur präzisen Bestandsverwaltung, Gramm-in-Meter-Berechnung und FDM/Resin-Angebotskalkulation.

## Funktionen & Tarife

### Kostenlose Funktionen (100% Offline, keine Werbung)
- **Unbegrenztes Spulenlager**: Marke, Material (PLA, PETG, ABS, TPU, ASA), Farbton, Düsen-/Betttemperaturen und Restgewicht.
- **Tara-Meter-Rechner**: Rechnet Nettogewicht (Brutto minus Leerspule) in Restmeter und Druckstunden um.
- **Druckkosten- & Stromrechner**: Materialkosten inkl. kWh-Stromtarif, Druckdauer und Ausschuss-Puffer.
- **Automatischer Gramm-Abzug**: Gebuchte Drucke ziehen verbrauchte Gramm direkt von der aktiven Spule ab.
- **JSON/CSV-Export & -Import**: Lokale Sicherung und Wiederherstellung.
- **Startbildschirm-Widget**: Knappe Spulen und letztes Angebot sofort sichtbar.

### Pro-Werkstatt-Funktionen
- **Gewerbliche Angebotskalkulation**: Maschinenabschreibung, Arbeitszeit, Inserts, Marktplatzgebühren und Gewinnmarge.
- **Mehrspulen-Zuweisungen**: Verwaltung von Multimaterial-Drucken.
- **Staffelpreis-Matrix**: Mengenrabatte für Großaufträge.
- **Feuchte- & Trocknungsprotokolle**: Überwachung feuchteempfindlicher Materialien (Nylon, PETG, TPU).
- **Gebrandete PDF- & Markdown-Angebote**: Professioneller Export für Kunden.
- **KI-Druckpreisberater**: Tipps zu Marge und Materialwahl.

## Datenschutz & Dual-Flavor-Architektur
- **`foss`**: 100% Open Source, keine Internetberechtigung, keine Tracker, kein GMS oder Firebase.
- **`play`**: Optionaler Google-/E-Mail-Login und isolierter Cloud-Sync.

## Aus dem Quellcode bauen
Erfordert JDK 17 und Android SDK (API 35):
```bash
./gradlew assembleFossDebug
```
Lizenziert unter der MIT-Lizenz ([LICENSE](../../LICENSE)).
