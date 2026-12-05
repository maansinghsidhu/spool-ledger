# SpoolLedger — Privacy Policy

**Last Updated:** 2026-12-03 · **Package IDs:** `com.spoolledger` (Google Play) · `io.appfactory.spoolledger` (FOSS)

> **Languages:** English | [Español](docs/i18n/PRIVACY_POLICY.es.md) | [Português (Brasil)](docs/i18n/PRIVACY_POLICY.pt-BR.md) | [Français](docs/i18n/PRIVACY_POLICY.fr.md) | [Deutsch](docs/i18n/PRIVACY_POLICY.de.md) | [Italiano](docs/i18n/PRIVACY_POLICY.it.md) | [日本語](docs/i18n/PRIVACY_POLICY.ja.md) | [한국어](docs/i18n/PRIVACY_POLICY.ko.md) | [简体中文](docs/i18n/PRIVACY_POLICY.zh-CN.md) | [हिन्दी](docs/i18n/PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](docs/i18n/PRIVACY_POLICY.id.md) | [Türkçe](docs/i18n/PRIVACY_POLICY.tr.md) | [العربية](docs/i18n/PRIVACY_POLICY.ar.md)

## 1. Local-First Workshop Storage
Your filament spool inventory, print deductions, drying cycle logs, and cost quotes are stored locally on your device in an offline Room database and DataStore preferences.

## 2. Zero Ads & Zero Trackers
SpoolLedger contains **no advertising SDKs**, **no behavioral analytics**, and **no third-party tracking or data-selling libraries**.

## 3. Open-Source Offline Mode (`foss` Flavor)
The open-source `foss` build (distributed on F-Droid, IzzyOnDroid, and GitHub Releases) declares **zero `INTERNET` permission** and includes no Google Play Services or Firebase SDKs. In the `foss` flavor (and when the `play` flavor is offline or unprovisioned), all inventory and AI advisor heuristics run 100% on your device.

## 4. Optional Cloud Sync & AI Print Advisor (`play` Flavor)
Account sign-in is strictly optional. If you choose to sign in with Google or Email/Password in the Google Play build, your spool vault, saved quotes, and workshop defaults are synced to an isolated SpoolLedger cloud workspace (`spool-ledger` Firestore database). You can log out with one tap or permanently delete your cloud account and synced data anytime from **Settings**.

When you tap **Analyze Quote & Spools** in the Google Play build, SpoolLedger transmits a concise print quote summary (job name, selected material, gram/cost/margin metrics, and your optional maker prompt) to **Google Gemini** via **Firebase AI Logic** to generate recommendations. If the device is offline or Firebase is unprovisioned, the advisor falls back to on-device heuristics with no network request.

## 5. Data Portability & Control
You retain full ownership of your data at all times:
- Export or import your entire spool vault as open JSON or CSV directly from **Settings**.
- Clear temporary exported quote PDFs and cached advisor responses with one tap.
- Permanently delete your cloud account directly inside the app.

## 6. Informational Estimates Disclaimer
Cost quotes, filament length physics calculations, and drying or material recommendations are informational workshop estimates. Always verify printer nozzle/bed temperatures, spool weights, and commercial pricing before production.
