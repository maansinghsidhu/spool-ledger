# SpoolLedger — Datenschutzerklärung

**Stand:** 2026-12-03 · **Paket-ID:** `io.appfactory.spoolledger`

> **Sprachen:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | Deutsch | [Italiano](PRIVACY_POLICY.it.md) | [日本語](PRIVACY_POLICY.ja.md) | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. Lokale Speicherung zuerst
Dein Spulenlager, Druckabzüge, Trocknungsprotokolle und Angebote werden lokal auf deinem Gerät in einer Offline-Room-Datenbank gespeichert.

## 2. Keine Werbung & keine Tracker
SpoolLedger enthält **keine Werbe-SDKs**, **keine Verhaltensanalysen** und **keine Tracking- oder Datenverkaufs-Bibliotheken**.

## 3. Open-Source-Offline-Modus (`foss`-Variante)
Der `foss`-Build deklariert **keine `INTERNET`-Berechtigung** und enthält weder Google Play Services noch Firebase. In der `foss`-Variante (sowie im Offline-/Fallback-Modus der `play`-Variante) laufen Inventar und KI-Berater-Heuristiken zu 100% lokal auf dem Gerät.

## 4. Optionaler Cloud-Sync & KI-Druckberater (`play`-Variante)
Eine Anmeldung ist völlig optional. Wenn du dich im Google-Play-Build mit Google oder E-Mail anmeldest, werden deine Daten in einem isolierten Cloud-Bereich (`spool-ledger`) gesichert. Du kannst dich jederzeit abmelden oder dein Cloud-Konto unter **Einstellungen** dauerhaft löschen.

Wenn du in der Google-Play-Version den **KI-Druckberater** aufrufst, überträgt SpoolLedger eine kompakte Angebotszusammenfassung (Auftragsname, Material, Kosten-/Gramm-/Margenwerte und optionale Frage) über **Firebase AI Logic** an **Google Gemini** (bei Offline-Betrieb erfolgt automatisch ein lokaler Fallback).

## 5. Datenportabilität & Kontrolle
Exportiere oder importiere dein Lager jederzeit als JSON oder CSV unter **Einstellungen**, leere den PDF-Cache mit einem Tipp oder lösche dein Konto direkt in der App.

## 6. Hinweis zu Schätzungen
Kostenangebote, Längenberechnungen und Trocknungshinweise sind unverbindliche Werkstatt-Schätzwerte. Prüfe vor gewerblicher Produktion stets Temperaturen, Gewichte und Preise.
