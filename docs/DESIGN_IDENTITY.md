# Design Identity — SpoolLedger (`io.appfactory.spoolledger`)

## 1. Visual Archetype & Brand Mood
- **Archetype**: **Extruder Industrial & Prusa-Inspired Maker Bench** (precision CNC-extrusion geometry meets tactile desktop 3D printer workshop instrument).
- **Brand Mood**: Anodized aluminum extrusion rails, matte prototyping resin plates, glowing hotend orange accents, calibration-violet telemetry, and crisp tabular measurements. Zero marketing fluff, zero glossy SaaS gradients — every card reads like a calibrated maker bench readout.

## 2. Color System (Light & Dark)
Material You dynamic color is supported as an **optional** Settings toggle (default `false`) so the signature Extruder Industrial identity shines immediately on launch and in store screenshots.

### Light Theme — Matte Prototyping Bench
| Role | Hex | Usage |
|---|---|---|
| `background` | `#F5F6F8` | Matte prototyping-white canvas |
| `surface` | `#F5F6F8` | Screen backdrop |
| `surfaceContainerLowest` | `#FFFFFF` | Elevated cards, spool vault tiles, quote sheets |
| `surfaceContainerLow` | `#EFEFF3` | Recessed numeric inputs, metric chips |
| `surfaceContainer` | `#E6E8ED` | Bottom nav bar & segmented controls |
| `surfaceContainerHigh` | `#DCE0E7` | Borders, gauge tracks |
| `onSurface` | `#141619` | Primary extrusion charcoal ink |
| `onSurfaceVariant` | `#4B525E` | Secondary labels & metadata (contrast > 6.5:1) |
| `primary` | `#EA580C` | Filament-Orange — primary CTAs, hotend highlights |
| `onPrimary` | `#FFFFFF` | Text/icons on Filament-Orange |
| `primaryContainer` | `#FFEDD5` | Highlight badges, active selection |
| `onPrimaryContainer` | `#7C2D12` | High-contrast label on primary container |
| `secondary` | `#7C3AED` | Calibration-Violet — Pro features, AI Advisor, tare solver |
| `onSecondary` | `#FFFFFF` | Text/icons on Calibration-Violet |
| `secondaryContainer` | `#EDE9FE` | Pro feature pills, humidity dry alerts |
| `onSecondaryContainer` | `#4C1D95` | High-contrast label on secondary container |
| `tertiary` | `#047857` | Build-Plate Emerald — healthy margin, dry filament OK |
| `error` | `#DC2626` | Low-spool critical alert, negative margin warning |

### Dark Theme — Anodized Extrusion Bench
| Role | Hex | Usage |
|---|---|---|
| `background` | `#141619` | Dark anodized extrusion chassis |
| `surface` | `#141619` | Screen backdrop |
| `surfaceContainerLowest` | `#0E1013` | Deep recessed well |
| `surfaceContainerLow` | `#1C1F24` | Spool cards & cost breakdown cards |
| `surfaceContainer` | `#23272E` | Bottom bar & dialogs |
| `surfaceContainerHigh` | `#2D323B` | Chips, gauge tracks, dividers |
| `onSurface` | `#F1F3F6` | Crisp white-silver bench ink |
| `onSurfaceVariant` | `#A6AFBD` | Secondary telemetry labels (contrast > 7:1) |
| `primary` | `#FB923C` | Luminous Filament-Orange for dark surfaces |
| `onPrimary` | `#2A0E02` | High-contrast dark ink on orange |
| `primaryContainer` | `#7C2D12` | Active accent container |
| `onPrimaryContainer` | `#FFEDD5` | Legible tint on container |
| `secondary` | `#A78BFA` | Luminous Calibration-Violet |
| `onSecondary` | `#1E0B4B` | High-contrast ink on violet |
| `secondaryContainer` | `#3B1E78` | Pro badges & AI Advisor panel |
| `onSecondaryContainer` | `#EDE9FE` | Legible tint on container |
| `tertiary` | `#34D399` | Healthy margin & dry-box green |
| `error` | `#F87171` | Critical spool/humidity alert |

## 3. Bundled SIL OFL Typography Pairing
All fonts are bundled locally in `app/src/main/res/font/` (zero runtime font downloads):
- **Display & Headings**: `Space Grotesk` (`Regular`, `Medium`, `Bold`) — geometric industrial character for titles, spool brand names, and section headers.
- **UI Body & Controls**: `IBM Plex Sans` (`Regular`, `Medium`, `SemiBold`, `Bold`) — technical clarity at 100%–150% system font scale.
- **Numeric Telemetry**: `JetBrains Mono` (`Regular`, `Medium`) with `fontFeatureSettings = "tnum"` for all gram (`g`), meter (`m`), temperature (`°C`), power (`kWh`), currency (`$`), and margin (`%`) readouts so digits never jitter during live edits.

## 4. Signature Interactive Canvas & Tactile Haptics
- **2D Filament Spool Ring Gauge (`SpoolRingGaugeCanvas`)**: Custom Compose `Canvas` rendering a realistic overhead 3D-printer filament spool:
  - Outer matte flange with subtle machined bevel ring
  - Concentric filament winding arc dynamically tinted to each spool's actual hex color (e.g., Prusa Orange `#EA580C`, Matte Black `#1F2937`, Silk Teal `#0D9488`, Glow Lime `#65A30D`)
  - Winding thickness scales smoothly with remaining percentage (`remainingGrams / initialNetGrams`), animated with spring physics (`animateFloatAsState`)
  - Inner hub spokes + hollow arbor core displaying remaining grams & meters in tabular `JetBrains Mono`
  - Tap-to-inspect or drag/quick-deduct triggers `HapticFeedbackType.TextHandleMove` / `LongPress` feedback.
- **Cost Breakdown Stacked Bar Canvas (`QuoteBreakdownBar`)**: Crisp segmented bar visualizing Material, Electricity, Depreciation, Labor, Fees, and Net Profit proportions in real time.

## 5. Native Android Superpowers
1. **Jetpack Glance Home Screen Widget (`SpoolLedgerGlanceWidget`)**: Displays low-filament spool warnings (`< 200g` remaining) and the latest saved print cost quote, tapping directly into the app.
2. **Static App Shortcuts (`res/xml/shortcuts.xml`)**: Long-press launcher icon for 1-tap `Deduct Print Grams`, `New Cost Quote`, or `Add Spool` (routed cleanly via `Intent` extras in `MainActivity`).
3. **Branded Customer Quote PDF & Markdown Share**: Generates a formatted Markdown invoice and a multi-section Android `PdfDocument` saved to app cache and shared via `FileProvider` (`ACTION_SEND`).

## 6. Layout, Accessibility & Resilience Standards
- **Edge-to-Edge**: `enableEdgeToEdge()`, proper `Scaffold` insets, `imePadding()` on modal sheets/dialogs.
- **Instant Value**: Pre-seeded with 4 realistic starter spools (Prusament PLA Orange, Polymaker PETG Teal, eSUN ABS+ Graphite, Bambu TPU 95A Slate) and 1 sample print quote on first run — plus a dismissible 1-card welcome banner (no multi-page onboarding gate, zero login wall).
- **Font Scale 150% & Rotation**: All cards use `maxLines` + `TextOverflow.Ellipsis`, `FlowRow` / responsive wrapping for metric chips, `LazyColumn` / `verticalScroll` on all forms, and `rememberSaveable` / `ViewModel` state retention across rotation.
- **Touch Targets & Semantics**: Minimum `48.dp` touch targets, `contentDescription` on all icon buttons, and stable `Modifier.testTag(...)` on navigation tabs, FABs, inputs, deduction actions, quote controls, and the `Free <-> Pro Preview` toggle.
