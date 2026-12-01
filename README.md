# SpoolLedger

[![F-Droid](https://img.shields.io/badge/F-Droid-blue.svg)](https://f-droid.org)
[![IzzyOnDroid](https://img.shields.io/badge/IzzyOnDroid-Repo-orange.svg)](https://apt.izzysoft.de/)
[![Google Play](https://img.shields.io/badge/Google%20Play-Store-green.svg)](https://play.google.com/store/apps/details?id=io.appfactory.spoolledger)
[![GitHub Releases](https://img.shields.io/github/v/release/appfactory/spool-ledger?include_prereleases)](https://github.com/appfactory/spool-ledger/releases)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

**SpoolLedger** (`io.appfactory.spoolledger`) is an offline-first Android application designed for 3D printing hobbyists, makers, and print farms. It provides precise filament spool inventory tracking, automatic gram-to-meter physics calculations, and a comprehensive FDM/resin print cost quoter.

---

## Features & Tiers

### Free Features (100% Offline, Zero Ads)
- **Unlimited Spool Vault**: Track filament brand, material (PLA, PETG, ABS, TPU, ASA), exact color swatch, nozzle/bed temperature ranges, and remaining weight.
- **Scale Weight Calculator**: Convert net spool weight (gross minus empty spool tare) into precise remaining meters and print time estimates.
- **Print Cost Calculator**: Calculate exact material cost based on gram consumption, electricity kWh rates, print duration, and failure safety buffers.
- **Inventory Deduction**: Instantly log completed print jobs to automatically deduct consumed grams from the active spool.
- **Data Portability**: Export and import your entire inventory and print history via offline JSON and CSV backups.

### Pro Tier (Runtime Preview Switcher)
- **Commercial Quote Builder**: Include printer hourly depreciation, labor rates, hardware inserts, marketplace platform fees, and profit margins.
- **Batch & Multi-Spool Pricing**: Manage multi-material print jobs with complex multi-spool usage breakdowns.
- **Moisture & Storage Logging**: Track filament drying logs and moisture-sensitive material alerts (Nylon, PETG, TPU).
- **Professional Invoicing**: Export branded customer-ready print quote PDFs and Markdown invoices.
- **AI Print Advisor**: Get intelligent margin recommendations and material swap suggestions (Firebase AI Logic in `play`, offline heuristic engine in `foss`).

> *Note: You can test all Pro features instantly using the runtime **Free ↔ Pro Preview Switcher** located in the app Settings, requiring no upfront purchase or login.*

---

## Privacy Guarantee

| Feature | FOSS Flavor (`foss`) | Play Store Flavor (`play`) |
| :--- | :--- | :--- |
| **Ads** | None | None |
| **Trackers & Analytics** | None | Optional Crashlytics / Remote Config |
| **Internet Permission** | Removed (`android.permission.INTERNET` omitted) | Required for Google Auth & Firebase Sync |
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
git clone https://github.com/appfactory/spool-ledger.git
cd spool-ledger

# Assemble FOSS debug APK
./gradlew assembleFossDebug
```

---

## License

Distributed under the MIT License. See [LICENSE](LICENSE) for more information.
