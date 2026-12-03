# SpoolLedger

![SpoolLedger Feature Graphic](fastlane/metadata/android/en-US/images/featureGraphic.png)

<!-- SCREENSHOTS:START -->
## Screenshots

| Screen 1 | Screen 2 | Screen 3 | Screen 4 |
| :---: | :---: | :---: | :---: |
| <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="210" alt="spool-ledger screenshot 1" /> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="210" alt="spool-ledger screenshot 2" /> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" width="210" alt="spool-ledger screenshot 3" /> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.png" width="210" alt="spool-ledger screenshot 4" /> |
<!-- SCREENSHOTS:END -->

> **Offline-first 3D printing filament spool vault, meter physics calculator & print cost quoter — zero ads, zero mandatory sign-up.**

> **Languages:** English | [Español](docs/i18n/README.es.md) | [Português (Brasil)](docs/i18n/README.pt-BR.md) | [Français](docs/i18n/README.fr.md) | [Deutsch](docs/i18n/README.de.md) | [Italiano](docs/i18n/README.it.md) | [日本語](docs/i18n/README.ja.md) | [한국어](docs/i18n/README.ko.md) | [简体中文](docs/i18n/README.zh-CN.md) | [हिन्दी](docs/i18n/README.hi.md) | [Bahasa Indonesia](docs/i18n/README.id.md) | [Türkçe](docs/i18n/README.tr.md) | [العربية](docs/i18n/README.ar.md)

[![Website](https://img.shields.io/badge/Website-Northfield%20Software-teal.svg)](https://maansinghsidhu.github.io/northfield-software-ltd/apps/spool-ledger.html)
[![F-Droid](https://img.shields.io/badge/F-Droid-blue.svg)](https://f-droid.org)
[![IzzyOnDroid](https://img.shields.io/badge/IzzyOnDroid-Repo-orange.svg)](https://apt.izzysoft.de/)
[![Google Play](https://img.shields.io/badge/Google%20Play-Store-green.svg)](https://play.google.com/store/apps/details?id=io.appfactory.spoolledger)
[![GitHub Releases](https://img.shields.io/github/v/release/maansinghsidhu/spool-ledger?include_prereleases)](https://github.com/maansinghsidhu/spool-ledger/releases)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

**SpoolLedger** (`io.appfactory.spoolledger`) is an offline-first Android application designed for 3D printing hobbyists, makers, and print farms. It provides precise filament spool inventory tracking, automatic gram-to-meter physics calculations, and a comprehensive FDM/resin print cost quoter.

- **Official App Page & Privacy Policy:** [SpoolLedger on Northfield Software](https://maansinghsidhu.github.io/northfield-software-ltd/apps/spool-ledger.html)
- **Direct FOSS APK Downloads:** [GitHub Releases](https://github.com/maansinghsidhu/spool-ledger/releases)

---

## Features & Tiers

### Free Features (100% Offline, Zero Ads)
- **Unlimited Spool Vault**: Track filament brand, material (PLA, PETG, ABS, TPU, ASA), exact color swatch, nozzle/bed temperature ranges, and remaining weight.
- **Scale-Minus-Tare Meter Calculator**: Convert net spool weight (gross minus empty spool tare) into precise remaining meters and print time estimates.
- **Print Cost & Electricity Calculator**: Calculate exact material cost based on gram consumption, electricity kWh rates, print duration, and failure safety buffers.
- **Automatic Gram Deduction**: Instantly log completed print jobs to automatically deduct consumed grams from the active spool.
- **JSON/CSV Export & Import**: Backup and restore your entire inventory and print history via offline JSON and CSV backups.
- **Home Screen Widget**: Monitor active spool weights and quick-log prints straight from your home screen.

### Pro Workshop Features
- **Commercial Quote Builder**: Include printer hourly depreciation, labor rates, hardware inserts, marketplace platform fees, and profit margins.
- **Multi-Spool Allocations**: Manage multi-material print jobs with complex multi-spool usage breakdowns.
- **Batch Volume Pricing Matrix**: Calculate tiered pricing for bulk custom orders.
- **Storage & Drying Humidity Logs**: Track filament drying logs and moisture-sensitive material alerts (Nylon, PETG, TPU).
- **Branded PDF & Markdown Quotes**: Export professional customer-ready print quotes and invoices.
- **AI Print-Pricing Advisor**: Get intelligent margin recommendations and material swap suggestions.

---

## Privacy Guarantee & Flavor Comparison

| Feature | FOSS Flavor (`foss`) | Play Store Flavor (`play`) |
| :--- | :--- | :--- |
| **Ads** | None | None |
| **Trackers & Analytics** | None | Optional Crashlytics / Remote Config |
| **Network & Sync** | Strict 100% Offline (No Internet Permission) | Optional Google Sign-In, Email Auth & Isolated Cloud Sync |
| **Data Storage** | Local Room Database (Fully Offline) | Local Room Database + Optional Cloud Sync |

---

## Dual-Flavor Architecture

SpoolLedger is built with a strict dual-flavor architecture:
- **`foss`**: 100% open-source, zero analytics, zero Google Play Services dependency, ideal for F-Droid and reproducible builds.
- **`play`**: Includes Google Play billing entitlements, Google Credential Manager authentication, and Firebase integrations.

---

## Build From Source

Prerequisites: JDK 17, Android SDK (API 35), Gradle 8.x.

```bash
# Clone the repository
git clone https://github.com/maansinghsidhu/spool-ledger.git
cd spool-ledger

# Assemble FOSS debug APK
./gradlew assembleFossDebug
```

---

## License

Distributed under the MIT License. See [LICENSE](LICENSE) for more information.
