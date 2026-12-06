# SpoolLedger (`io.appfactory.spoolledger` / `com.spoolledger`) — Deep QA Button, Feature, Screenshot & 13-Language Visual Audit Report

**Audit Date**: 2026-12-06  
**Pull Request**: [#5 — Deep QA: Complete Button Audit, Localized AI Advisor & 13-Locale Maestro E2E](https://github.com/maansinghsidhu/spool-ledger/pull/5)  
**Verified App Commit**: `8c03336` (`feat/deep-qa-button-i18n-audit`)  
**Verified KVM Emulator CI Run**: [GitHub Actions Run #47687867061](https://github.com/maansinghsidhu/spool-ledger/actions/runs/47687867061) (`conclusion: success`)  
**CI Artifact Archive**: `ci-review-artifacts-47687867061` (`app-foss-release-unsigned.apk`, `app-play-release-unsigned.apk`, `buttons_contact_sheet.png`, `i18n_contact_sheet.png`, 42 button PNGs, 26 locale PNGs, `maestro-report.xml`, `maestro-run.mp4`, `logcat.txt`)

---

## 1. Executive Summary & CI Gate Status

| Gate / Verification Layer | Result | Details |
|---|---|---|
| **Stage 1 — Static Analysis & Tests** | **PASS** | `spotlessCheck`, `detekt` (`maxIssues: 0`), `lintFossDebug`, `testFossDebugUnitTest`, `testPlayDebugUnitTest` |
| **Stage 2 — R8 Dual-Flavor Builds** | **PASS** | `app-foss-release-unsigned.apk` (`io.appfactory.spoolledger`) & `app-play-release-unsigned.apk` (`com.spoolledger`) |
| **FOSS Binary Purity & 16 KB Alignment** | **PASS** | Zero GMS/Firebase/trackers in FOSS APK; Android 15+ 16 KB ELF alignment verified |
| **KVM API 33 Maestro E2E Suite** | **PASS (4/4)** | `deduct-print-and-cost-calc` (75.9s), `launch-and-add-spool` (86.5s), `settings-and-subscription-audit` (87.0s), `pro-preview-and-commercial-quote` (74.1s) |
| **Logcat 0-Crash Gate** | **PASS** | `0` `FATAL EXCEPTION` or `ANR in io.appfactory.spoolledger` entries across full E2E + 13-locale sweep (`logcat.txt`) |
| **13-Language Resource Validator** | **PASS** | `python scripts/validate_i18n.py spool-ledger`: 100% key parity, valid format specifiers, `supportsRtl="true"`, zero untranslated leftovers |
| **13-Language Emulator Sweep** | **PASS (26/26)** | 2 real emulator screens (`01_home`, `02_settings`) per locale across all 13 target locales inspected visually |

---

## 2. Button, Control & Feature Verification (`buttons_contact_sheet.png` + `buttons/*.png`)

All 4 Maestro flows executed against the compiled debug APK (`io.appfactory.spoolledger`) on KVM API 33 (`pixel_6`), capturing 42 individual screenshots (`01_vault_launch.png` – `42_settings_dev_free.png`) compiled into `buttons_contact_sheet.png`.

| Flow / Area | Screenshot(s) | Controls Exercised | Verified Real Functional Result |
|---|---|---|---|
| **Vault Launch & Onboarding** | `01_vault_launch.png`, `02_vault_welcome_dismissed.png` | Cold launch, `btn_dismiss_onboarding` (`X`) | App renders 4 seeded spools (`2.36 kg`, `1 LOW <200g`), dismisses banner & persists state |
| **Material Filter Chips & Empty State** | `03_vault_filter_petg.png`, `04_vault_filter_empty.png` | `chip_filter_petg`, chip swipe, `chip_filter_resin`, `btn_empty_add_spool`, `btn_cancel_spool_dialog`, `chip_filter_all` | Filters live to `PolyLite PETG Teal` (hides `PLA Prusa Orange`), displays empty CTA on Resin, opens/cancels add dialog, restores all |
| **Add / Edit / Delete Spool CRUD** | `05_vault_add_dialog.png`, `06_vault_spool_added.png`, `07_vault_edit_dialog.png`, `08_vault_spool_deleted.png` | `fab_add_spool`, `input_spool_brand`, `input_spool_name`, `btn_save_spool`, `btn_edit_first`, `btn_delete_spool` | Inserts `"Overture Matte PLA Brick"` (`1000g`, KPI `5 spools / 3.36 kg`), opens Edit dialog, deletes spool cleanly (`"Spool removed from vault"`, KPI back to `4 / 2.36 kg`) |
| **Scale Weight-Minus-Tare Calculator** | `09_vault_scale_dialog.png`, `10_vault_scale_applied.png` | `btn_scale_first`, `input_scale_gross` (`701` - `201` tare), `btn_apply_scale` | Live-solves `500 g` (`167.6 m`), commits to Room DB, updates card gauge (`500g / 50%`), `168 m left`, `ON RACK 2.12 kg`, snackbar `"Updated spool weight to 500 g"` |
| **Print Deduction (`Vault`)** | `11_vault_deduct_dialog.png`, `12_vault_deducted_spool.png` | `btn_deduct_first`, `btn_confirm_deduct` | Previews `AFTER PRINT 695 g` / `$1.35`, deducts `45 g` (`"Deducted 45 g for Bench Bracket"`), updates card to `695g / 70%`, KPI `2.31 kg` |
| **Quote Calculator (`Free Mode`)** | `13_quote_free_base.png`, `14_quote_saved_free.png`, `15_quote_loaded_saved.png`, `16_quote_deleted_saved.png`, `17_quote_log_and_deduct.png`, `18_quote_unlock_pro_banner.png` | `nav_quote`, `input_quote_job`, `input_quote_grams`, `btn_save_quote`, `card_saved_quote_first`, `btn_delete_quote_first`, `btn_quote_log_deduct`, `btn_unlock_pro_banner` | Computes base cost (`$2.91` -> `$4.07` for `120 g`), saves `"Gearbox Housing"`, reloads quote on tap, deletes saved quote, deducts `120 g` from spool, opens `SpoolLedger Plans` |
| **Dry & AI -> Subscription -> Pro Preview** | `19_drylab_explore_pro.png`, `20_sub_upgrade_dialog.png`, `21_sub_pro_enabled.png`, `22_sub_restore_purchases.png` | `nav_dry_ai`, `btn_drylab_explore_pro`, `plan_monthly`, `plan_lifetime`, `plan_yearly`, `btn_upgrade_plan`, `btn_enable_pro_dialog`, `btn_restore_purchases`, `btn_close_subscription` | Switches billing tier options, opens preview dialog, enables `PRO ACTIVE` state, refreshes entitlements via `Restore Purchases` |
| **Commercial Quote, Multi-Spool & Exports (`Pro Mode`)** | `23_quote_multispool_added.png`, `24_quote_commercial_matrix.png`, `25_quote_share_markdown.png`, `26_quote_export_pdf.png` | `btn_add_multispool`, `switch_commercial_mode`, `btn_share_markdown`, `btn_export_pdf` | Appends `Polymaker Machined Teal · 25 g`, renders Commercial Quote Builder & `1x–50x` batch discount matrix, launches system Share sheet with Markdown quote and generated PDF (`FileProvider`) |
| **AI Print Advisor & Drying Log (`Pro Mode`)** | `27_drylab_ai_advisor.png`, `28_drylab_log_dry_dialog.png`, `29_drylab_drying_saved.png` | `input_advisor_prompt`, `btn_run_ai_advisor`, `btn_log_dry_first`, `btn_save_drying` | Generates structured audit (`Gridfinity 3x4 Bin — PLA Pricing & Filament Audit`), logs `45°C · 22% RH` drying cycle and updates humidity status |
| **Settings, Theme, Language, Backup, Legal & Dev Toggles** | `30_settings_top.png`, `31_settings_theme_dark.png`, `32_settings_theme_light.png`, `33_settings_switches.png`, `34_settings_language_dialog.png`, `35_settings_workshop_saved.png`, `36_settings_import_dialog.png`, `37_settings_cache_cleared.png`, `38_settings_privacy_dialog.png`, `39_settings_terms_dialog.png`, `40_settings_licenses_dialog.png`, `41_settings_dev_pro.png`, `42_settings_dev_free.png` | `nav_settings`, `chip_theme_dark/light/system`, `switch_dynamic_color`, `switch_haptics`, `card_language_picker`, `btn_save_workshop_defaults`, `btn_import_json`, `btn_export_json`, `btn_export_csv`, `btn_clear_cache`, `btn_privacy_policy`, `btn_terms_of_service`, `btn_licenses`, `btn_share_app`, `btn_toggle_dev_section`, `toggle_tier_pro`, `toggle_tier_free` | Switches Dark/Light/System themes cleanly with high contrast, toggles switches, opens 14-option language picker, saves workshop defaults, opens JSON import/export/CSV share choosers, clears cache, displays Privacy/Terms/Licenses dialogs, and toggles `PRO`/`Free Bench` at runtime |

> **JVM / Robolectric Verification Notes**: Play flavor auth flows (`AuthScreen` Google/email/password reset/2-step delete + Cloud Sync) and Glance Widget / App Shortcuts (`com.spoolledger` & `io.appfactory.spoolledger`) remain covered under `testFossDebugUnitTest` & `testPlayDebugUnitTest`, alongside expanded `AppRootUiTest` and 13-locale `LocalizationTest` checks.

---

## 3. 13-Language Visual, Overflow & RTL Audit (`i18n_contact_sheet.png` + `i18n/*.png`)

Every locale was applied on the live API 33 KVM emulator using `adb shell cmd locale set-app-locales io.appfactory.spoolledger --locales "<locale>"`, force-stopped, cleanly launched, and inspected across Home (`_01_home.png`) and Settings (`_02_settings.png`).

| Locale | Screenshots | RTL / Script Rendering | Overflow / Clipping | Untranslated English Check | Verdict |
|---|---|---|---|---|---|
| `en` | `en_01_home.png`, `en_02_settings.png` | LTR Latin baseline | None | Baseline | **PASS** |
| `es` | `es_01_home.png`, `es_02_settings.png` | LTR Latin (`Bobinas`, `Presupuesto`) | None | Clean Spanish UI | **PASS** |
| `pt-BR` | `pt-BR_01_home.png`, `pt-BR_02_settings.png` | LTR Latin (`Carretéis`, `Orçamento`) | None | Clean Portuguese (Brazil) UI | **PASS** |
| `fr` | `fr_01_home.png`, `fr_02_settings.png` | LTR Latin (`Bobines`, `Paramètres`) | None | Clean French UI | **PASS** |
| `de` | `de_01_home.png`, `de_02_settings.png` | LTR Latin (`Kalkulation`, `Einstellungen`) | None | Clean German UI | **PASS** |
| `it` | `it_01_home.png`, `it_02_settings.png` | LTR Latin (`Archivio`, `Preventivo`) | None | Clean Italian UI | **PASS** |
| `ja` | `ja_01_home.png`, `ja_02_settings.png` | CJK Hiragana/Katakana/Kanji crisp | None | Clean Japanese UI | **PASS** |
| `ko` | `ko_01_home.png`, `ko_02_settings.png` | Hangul crisp & balanced | None | Clean Korean UI | **PASS** |
| `zh-CN` | `zh-CN_01_home.png`, `zh-CN_02_settings.png` | Simplified Chinese crisp | None | Clean Simplified Chinese UI | **PASS** |
| `hi` | `hi_01_home.png`, `hi_02_settings.png` | Devanagari ligatures clean | None | Clean Hindi UI | **PASS** |
| `id` | `id_01_home.png`, `id_02_settings.png` | LTR Latin (`Gulungan`, `Timbangan`) | None | Clean Indonesian UI | **PASS** |
| `tr` | `tr_01_home.png`, `tr_02_settings.png` | Turkish diacritics crisp | None | Clean Turkish UI | **PASS** |
| `ar` | `ar_01_home.png`, `ar_02_settings.png` | **RTL mirrored cleanly** (`سبول ليدجر`, FAB bottom-left, nav bar RTL, `٢١٥°C / ٦٠°C`, `منخفض (<200 غ)`) | None | Fixed BiDi temp reversal & comparison mirroring | **PASS** |

---

## 4. Defects Discovered & Fixed During Audit

1. **Arabic (`ar`) BiDi Reordering & Comparison Symbol Mirroring (`app/src/main/res/values-ar/strings.xml`)**:
   - *Symptom*: In initial KVM screenshots (`47679289503` / `47685466925`), `vault_kpi_low` rendered `(<200)` visually backwards as `(>200)` due to BiDi bracket mirroring, and `vault_temps_format` (`%1$d°/%2$d°م`) triggered Unicode UBA Rule N1 neutral resolution between two Arabic-Indic (`AN`) numbers, swapping `215` and `60` and attaching both `°` signs asymmetrically (`٦٠/°٢١٥°C`).
   - *Fix*: Wrapped comparison thresholds with Unicode LRI/PDI (`&#x2066;...&#x2069;`) and updated `vault_temps_format` to `&#x2066;%1$d°C / %2$d°C&#x2069;` so strong `L` (`C`) breaks the `AN–AN` neutral chain cleanly (`٢١٥°C / ٦٠°C`, visually verified in `ar_01_home.png`).
2. **Offline AI Advisor Localization Across All 13 Locales (`AiAdvisorModels.kt`, `ContextAdvisorStrings.kt`, `PlatformAiAdvisorRepository.kt`, `UiText.kt`, `values*/strings.xml`)**:
   - *Symptom*: `OfflineFilamentAdvisorEngine` returned hardcoded English audit bullets, headlines, drying notes, and material swap tips regardless of selected app language.
   - *Fix*: Added `AdvisorStringResolver` + `ContextAdvisorStrings` wired through `AppLocaleManager.wrapContext(context)` across both `foss` and `play` repositories, localized all 20 advisor string keys across all 13 `values*/strings.xml` files, added recursive `UiText` format-arg resolution, and verified per-locale output in `LocalizationTest`.
3. **Play Flavor App Shortcuts Package Name (`app/src/play/res/xml/shortcuts.xml`)**:
   - Confirmed Play flavor (`com.spoolledger`) has dedicated `shortcuts.xml` using `android:targetPackage="com.spoolledger"` alongside FOSS (`io.appfactory.spoolledger`).
4. **FOSS Release Pro Preview Dialog Parity (`SubscriptionScreen.kt`)**:
   - Updated preview toggles/dialog confirmation guard to `BuildConfig.DEBUG || BuildConfig.FLAVOR == "foss"` so FOSS release builds preserve full non-billing Pro workshop preview functionality.
5. **Compose `AlertDialog` Measure Loop Under Robolectric (`VaultDialogs.kt`, `DryLabScreen.kt`, `SettingsScreen.kt`, `AuthScreen.kt`, `LegalAndAccountDialogs.kt`, `LanguageSettings.kt`)**:
   - *Symptom*: Interactive `AppRootUiTest` Robolectric tests hung for 60s (`AppNotIdleException`) on form `AlertDialog`s because nested `OutlinedTextField` / weighted `Row` inside platform-width `AlertDialog` triggered continuous re-measurement.
   - *Fix*: Applied `DialogProperties(usePlatformDefaultWidth = false)` + `Modifier.fillMaxWidth(0.92f).widthIn(max = 520.dp)` and `Modifier.fillMaxWidth()` on inner columns/rows, plus exposed `testTagsAsResourceId = true` for UiAutomator/Maestro interaction.
6. **UI Layout & RTL Spacing (`SubscriptionScreen.kt`, `QuoteScreen.kt`, `SpoolComponents.kt`, `DryLabScreen.kt`, `LanguageSettings.kt`, `VaultScreen.kt`)**:
   - Replaced `FlowRow` + `Modifier.weight(1f)` inside `SubscriptionLinksCard` with safe `Row` + `maxLines = 2`, added `padding(end = 8.dp)` on left columns beside badges/buttons, and normalized `testTagsAsResourceId`.
7. **Robolectric Memory & Task Ordering (`app/build.gradle.kts`)**:
   - Configured `maxHeapSize = "2048m"`, `forkEvery = 2`, `-XX:+UseG1GC`, and `testPlayDebugUnitTest.mustRunAfter(testFossDebugUnitTest)` to eliminate `ShadowArscApkAssets9` `OutOfMemoryError`.
8. **Maestro E2E Screenshot Collection & Assertions (`.maestro/*.yaml`, `.github/scripts/run_maestro.sh`)**:
   - Switched `.maestro/*.yaml` `takeScreenshot` calls to bare filenames collected recursively from Maestro test output (`$HOME/.maestro` / workspace) without self-copy collisions, targeted `card_saved_quote_first` explicitly instead of matching the input box text `"Gearbox Housing"`, and asserted real snackbar + TalkBack gauge semantics (`"Updated spool weight to 500 g"` & `".*500 grams.*"`) for Scale updates.
