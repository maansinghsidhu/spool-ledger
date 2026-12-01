# SpoolLedger (`io.appfactory.spoolledger`) — Product & Engineering Spec

- **Slug**: `spool-ledger`
- **Cluster**: 3D Printing & Maker Cost Management
- **Tagline**: Offline 3D printing filament spool inventory, remaining-weight tracker & true FDM/resin print cost quoter.
- **Primary ASO Keyword**: `3d print cost calculator filament tracker offline`
- **Secondary ASO Keywords**: `filament spool inventory app android`, `fdm print pricing quote calculator`, `3d printing material cost electricity`, `pla petg spool weight tracker`

## Design Archetype & Visual Identity
Extruder Industrial & Prusa-Inspired Maker Bench — dark anodized extrusion (#141619) / matte prototyping-white (#F5F6F8) surfaces, filament-orange (#EA580C) & calibration-violet (#7C3AED), Space Grotesk headings + JetBrains Mono gram/meter/watt figures, and an interactive Canvas 2D Filament Spool Ring Gauge dynamically tinted to each spool's actual hex color.

## Native Android Superpower
Glance Widget ('Low-Filament Spools & Last Quote') + App Shortcuts ('Deduct Print Grams', 'New Cost Quote', 'Add Spool') + Shareable Markdown/PDF Customer Print Quote.

## Core Hardware / Algorithmic Engine
Pure-Kotlin Filament Physics Engine (gram <-> meter conversion using filament diameter 1.75/2.85mm & material density PLA 1.24 / PETG 1.27 / ABS 1.04 / TPU 1.21 / ASA 1.07 g/cm³, gross-minus-tare remaining weight solver) + True Print Cost Quoter (material + kWh wattage + printer hourly depreciation + failure rate % + labor + platform fee + margin), Room DB (exportSchema = true).

## Free Tier Features (Generous, 100% Offline, Zero Ads)
- Unlimited offline filament spool vault tracking brand, material (PLA/PETG/ABS/TPU/ASA), color swatch, nozzle/bed temps & remaining grams/meters
- Interactive Spool Weight-to-Remaining-Meters Calculator (weigh spool on kitchen scale minus tare weight)
- Core 3D Print Cost Calculator (filament weight, electricity kWh rate, print duration & failure buffer) with zero ads
- One-tap 'Log Print Job' that automatically deducts used grams from the selected spool
- JSON & CSV spool inventory backup offline

## Pro Tier Features (Local `Free <-> Pro Preview` Toggle via `EntitlementRepository`)
- Full Commercial Print Quote Builder (printer depreciation/hr, post-processing labor, hardware inserts, marketplace fees & profit margin)
- Multi-Color / Multi-Spool Print Cost & Batch Quantity Discount Matrix
- Filament Drying & Storage Humidity Log with moisture-sensitive material alerts (Nylon/PETG/TPU)
- Branded Customer Quote PDF & Markdown Invoice Export
- AI Print-Pricing & Filament Advisor (Gemini via Firebase AI Logic in src/play/, offline rule engine in src/foss/): reviews print quotes for healthy margins and recommends drying temps and material swaps.

## PRO Tier AI Feature (Firebase AI Logic / Gemini in `src/play/`, Offline Heuristic in `src/foss/`)
AI Print-Pricing & Filament Advisor (Gemini via Firebase AI Logic in src/play/, offline rule engine in src/foss/): reviews print quotes for healthy margins and recommends drying temps and material swaps.

## Required Maestro E2E Flows
- `.maestro/launch-and-add-spool.yaml`
- `.maestro/deduct-print-and-cost-calc.yaml`
- `.maestro/pro-preview-and-commercial-quote.yaml`
