# SpoolLedger (`io.appfactory.spoolledger` / `com.spoolledger`) — Complete Button, Feature & Screen Audit Matrix

**Audit Date**: 2026-12-06  
**Scope**: 100% of screens, navigation tabs, FABs, dialogs, toggles, chips, forms, native Android superpowers, and Free/Pro controls across `foss` and `play` flavors.

---

## 1. Navigation, Top Bar, FAB & Native Android Superpowers

| # | Screen / Host | Control / Element | Test Tag / ID | Expected Real Function | Current Code Status |
|---|---|---|---|---|---|
| 1 | `AppRoot` Top Bar | `PRO` Badge | — | Visible only when `tier == AppTier.PRO` | ✅ Working (`SpoolTopBar`) |
| 2 | `AppRoot` Bottom Bar | `Vault` Tab | `nav_vault` | Switches to `SpoolTab.VAULT` | ✅ Working |
| 3 | `AppRoot` Bottom Bar | `Quote` Tab | `nav_quote` | Switches to `SpoolTab.QUOTE` | ✅ Working |
| 4 | `AppRoot` Bottom Bar | `Dry & AI` Tab | `nav_dry_ai` | Switches to `SpoolTab.DRY_AI` | ✅ Working |
| 5 | `AppRoot` Bottom Bar | `Settings` Tab | `nav_settings` | Switches to `SpoolTab.SETTINGS` | ✅ Working |
| 6 | `AppRoot` FAB | Add Filament Spool FAB | `fab_add_spool` | Opens `AddEditSpoolDialog` (`initialSpool = null`) on Vault tab | ✅ Working |
| 7 | `shortcuts.xml` | App Shortcuts (`deduct`, `quote`, `add_spool`) | — | Launches `MainActivity` into deduct dialog, Quote tab, or Add Spool dialog | 🔧 Fixed (`src/play/res/xml/shortcuts.xml` added for `com.spoolledger` package) |
| 8 | `SpoolLedgerGlanceWidget` | Home Screen Widget | — | Displays lowest spool + latest quote; tap launches `MainActivity`; auto-refreshes on DB mutation | ✅ Working |

---

## 2. Vault Screen (`VaultScreen.kt`) & Dialogs (`VaultDialogs.kt`)

| # | Screen / Dialog | Control / Element | Test Tag / ID | Expected Real Function | Current Code Status |
|---|---|---|---|---|---|
| 9 | `VaultScreen` | Dismiss Welcome Card (`X`) | `btn_dismiss_onboarding` | Sets `onboarding_dismissed = true` in DataStore and hides welcome banner | ✅ Working |
| 10 | `VaultScreen` | Material Filter Chips (`All`, `PLA`, `PETG`, `ABS`, `TPU`, `ASA`, `Nylon (PA)`, `Resin`) | `chip_filter_<mat>` | Filters `spools` by `FilamentMaterial` (tap active chip toggles back to `All`) | ✅ Working (added test tags) |
| 11 | `VaultScreen` (Empty) | `Add Spool` button | `btn_empty_add_spool` | Opens `AddEditSpoolDialog` when filtered list is empty | ✅ Working (added test tag) |
| 12 | `SpoolVaultCard` | `SpoolRingGaugeCanvas` tap | — | Opens `ScaleWeightDialog` for that spool | ✅ Working |
| 13 | `SpoolVaultCard` | `Edit` icon button | `btn_edit_first` (first card) | Opens `AddEditSpoolDialog(initialSpool = spool)` | ✅ Working (added test tag) |
| 14 | `SpoolVaultCard` | `Meters left` AssistChip | — | Opens `ScaleWeightDialog` for that spool | ✅ Working |
| 15 | `SpoolVaultCard` | `Nozzle/Bed Temp` AssistChip | — | Opens `AddEditSpoolDialog(initialSpool = spool)` | ✅ Working |
| 16 | `SpoolVaultCard` | `LOW` AssistChip (if `isLow`) | — | Opens `DeductPrintDialog` for that spool | ✅ Working |
| 17 | `SpoolVaultCard` | `Deduct Print` button | `btn_deduct_first` (first card) | Opens `DeductPrintDialog` with haptic feedback if enabled | ✅ Working |
| 18 | `SpoolVaultCard` | `Scale` button | `btn_scale_first` (first card) | Opens `ScaleWeightDialog` with haptic feedback if enabled | ✅ Working (added test tag) |
| 19 | `AddEditSpoolDialog` | Brand, Name, Remaining, Net, Price, Tare, Dia, Humidity inputs | `input_spool_brand`, `input_spool_name`, `input_spool_grams`, `input_spool_price` | Updates form state; survives config changes via `SpoolFormSaver` | ✅ Working (added `testTagsAsResourceId`) |
| 20 | `AddEditSpoolDialog` | Material chips (7) & Color Swatches (10) | — | Updates `material` and `colorHex`/`colorName` | ✅ Working |
| 21 | `AddEditSpoolDialog` | `Save Spool` button | `btn_save_spool` | Inserts/updates spool in Room DB, refreshes widget, posts status snackbar | ✅ Working |
| 22 | `AddEditSpoolDialog` | `Delete` button (Edit mode) | `btn_delete_spool` | Deletes spool from Room DB, refreshes widget, posts status snackbar | ✅ Working (added test tag) |
| 23 | `AddEditSpoolDialog` | `Cancel` button | `btn_cancel_dialog` | Dismisses dialog without saving | ✅ Working |
| 24 | `DeductPrintDialog` | Job Name, Grams Used, Hours inputs | `input_deduct_job`, `input_deduct_grams` | Live-computes `AFTER PRINT` grams & `FILAMENT COST` preview | ✅ Working |
| 25 | `DeductPrintDialog` | `Deduct Grams` button | `btn_confirm_deduct` | Deducts `gramsUsed` from spool in Room DB, inserts `PrintJobRecord`, posts snackbar | ✅ Working |
| 26 | `DeductPrintDialog` | `Cancel` button | — | Dismisses dialog without deducting | ✅ Working |
| 27 | `ScaleWeightDialog` | Gross Scale Weight & Empty Tare inputs | `input_scale_gross`, `input_scale_tare` | Live-solves net filament grams and remaining meters via `FilamentPhysicsEngine` | ✅ Working (added `testTagsAsResourceId` & tags) |
| 28 | `ScaleWeightDialog` | `Update Spool` button | `btn_apply_scale` | Updates `remainingGrams` in Room DB, refreshes widget, posts snackbar | ✅ Working (added test tag) |
| 29 | `ScaleWeightDialog` | `Cancel` button | — | Dismisses dialog without updating | ✅ Working |

---

## 3. Quote Screen (`QuoteScreen.kt`)

| # | Screen / Section | Control / Element | Test Tag / ID | Expected Real Function | Current Code Status |
|---|---|---|---|---|---|
| 30 | `QuoteSummaryCard` | `Save Quote` button | `btn_save_quote` | Saves `SavedQuote` to Room DB, adds to Saved Quotes list, posts snackbar | ✅ Working |
| 31 | `QuoteSummaryCard` | `Log & Deduct` button | `btn_quote_log_deduct` | Deducts `quoteBreakdown.totalGrams` from active spool and logs `PrintJobRecord` | ✅ Working (added test tag) |
| 32 | `QuoteSummaryCard` (Pro) | `Markdown` button | `btn_share_markdown` | Formats localized Markdown quote via `QuoteDocumentExporter` and launches `ACTION_SEND` | ✅ Working |
| 33 | `QuoteSummaryCard` (Pro) | `PDF Invoice` button | `btn_export_pdf` | Writes PDF to `cacheDir/quotes/`, gets `FileProvider` URI, launches `ACTION_SEND` | ✅ Working |
| 34 | `CoreQuoteInputsCard` | Job Name, Spool Chips, Grams, Hours, Watts, $/kWh, Failure % | `input_quote_job`, `input_quote_grams`, `input_quote_hours` | Recalculates `PrintCostBreakdown` in real time | ✅ Working |
| 35 | `MultiSpoolSection` (Pro) | `Add Spool` button | `btn_add_multispool` | Appends secondary `SpoolAllocation` to quote & updates `totalGrams` / cost bar | ✅ Working |
| 36 | `MultiSpoolSection` (Pro) | Remove Extra Spool (`Trash`) icon | — | Removes that `SpoolAllocation` from `extraAllocations` | ✅ Working |
| 37 | `CommercialQuoteCard` (Pro) | `Commercial Quote Builder` switch | `switch_commercial_mode` | Toggles commercial overheads (depreciation, labor, inserts, fee, margin, 1x–50x batch matrix) | ✅ Working |
| 38 | `CommercialQuoteCard` (Pro) | Customer, Machine $/hr, Labor min/hr, Inserts, Fee %, Margin % | — | Updates `PrintCostBreakdown` and 1x–50x `BatchTierRow` matrix live | ✅ Working (fixed RTL/long-label padding in `KeyValueRow`) |
| 39 | `CommercialProPromoCard` (Free) | `Explore Pro Workshop` button | `btn_unlock_pro_banner` | Opens `SubscriptionScreen` overlay | ✅ Working |
| 40 | `SavedQuoteRowCard` | Row tap | `card_saved_quote_first` | Loads saved quote parameters into `QuoteDraft` and posts snackbar | ✅ Working (added test tag) |
| 41 | `SavedQuoteRowCard` | `Delete` icon button | `btn_delete_quote_first` | Deletes `SavedQuote` from Room DB and posts snackbar | ✅ Working (added test tag) |

---

## 4. Dry & AI Screen (`DryLabScreen.kt`)

| # | Screen / Dialog | Control / Element | Test Tag / ID | Expected Real Function | Current Code Status |
|---|---|---|---|---|---|
| 42 | `AiAdvisorSectionCard` (Free) | `Explore Pro Workshop` button | `btn_drylab_explore_pro` | Opens `SubscriptionScreen` overlay | ✅ Working (added test tag) |
| 43 | `AiAdvisorSectionCard` (Pro) | Optional question input | `input_advisor_prompt` | Updates `advisor.prompt` in state | ✅ Working (added test tag) |
| 44 | `AiAdvisorSectionCard` (Pro) | `Analyze Quote & Spools` button | `btn_run_ai_advisor` | Runs `AiAdvisorRepository.analyzeQuoteAndSpools` (localized offline heuristic or Gemini in Play) | 🔧 Improved: localized offline advisor strings across all 13 languages |
| 45 | `SpoolHumidityCard` | `Pro` (Free) / `Log Dry` (Pro) button | `btn_log_dry_first` | Free: opens `SubscriptionScreen`; Pro: opens `LogDryingDialog` | ✅ Working (added test tag & column padding) |
| 46 | `LogDryingDialog` | Temp, Hours, Post-Dry Humidity, Notes inputs | — | Captures drying cycle inputs | ✅ Working (added `testTagsAsResourceId`) |
| 47 | `LogDryingDialog` | `Save Cycle` button | `btn_save_drying` | Updates spool `storageHumidityPct` + `lastDriedEpochMs`, inserts `DryingLogEntry`, posts snackbar | ✅ Working (added test tag) |
| 48 | `LogDryingDialog` | `Cancel` button | — | Dismisses dialog | ✅ Working |

---

## 5. Settings Screen (`SettingsScreen.kt`, `LanguageSettings.kt`, `LegalAndAccountDialogs.kt`)

| # | Screen / Dialog | Control / Element | Test Tag / ID | Expected Real Function | Current Code Status |
|---|---|---|---|---|---|
| 49 | `AccountSyncCard` (Play, SignedOut) | `Sign In / Create Account` | `btn_open_auth` | Opens `AuthScreen` overlay | ✅ Working |
| 50 | `AccountSyncCard` (Play, SignedIn) | `Sync Now`, `Log Out`, `Delete Account`, `Web Account Deletion` | `btn_sync_now`, `btn_logout`, `btn_delete_account` | Syncs Firestore snapshot, confirms logout, 2-step delete + reauth, or opens web deletion | ✅ Working |
| 51 | `PlanOverviewCard` | `View Plans & Compare Features` | `btn_open_subscription` | Opens `SubscriptionScreen` overlay | ✅ Working |
| 52 | `AppearanceAndPrefsCard` | `System` / `Light` / `Dark` chips | `chip_theme_system`, `chip_theme_light`, `chip_theme_dark` | Persists theme override to DataStore & updates app theme live | ✅ Working (added test tags) |
| 53 | `AppearanceAndPrefsCard` | `Material You Dynamic Color` switch | `switch_dynamic_color` | Persists `dynamic_color` in DataStore & updates color scheme | ✅ Working (added test tag) |
| 54 | `AppearanceAndPrefsCard` | `Tactile Haptics` switch | `switch_haptics` | Persists `haptics_enabled` in DataStore | ✅ Working (added test tag) |
| 55 | `LanguageSectionCard` | Language row tap | `card_language_picker` | Opens `LanguagePickerDialog` | ✅ Working (added test tag) |
| 56 | `LanguagePickerDialog` | 14 Radio options (System + 13 locales) & `Cancel` | `btn_cancel_language` | Sets app locale via `LocaleManager` (API 33+) / `AppLocaleManager` & recreates | ✅ Working (added `testTagsAsResourceId`) |
| 57 | `WorkshopDefaultsCard` | Studio Name, Rate, Printer inputs + `Save Defaults` | `input_workshop_studio`, `btn_save_workshop_defaults` | Persists defaults to DataStore, updates `QuoteDraft`, posts snackbar | ✅ Working (added test tags) |
| 58 | `DataPrivacyCard` | `Export JSON` / `Export CSV` | `btn_export_json`, `btn_export_csv` | Exports inventory JSON/CSV & launches `ACTION_SEND` share chooser + snackbar | ✅ Working (added test tags) |
| 59 | `DataPrivacyCard` | `Import JSON` -> `ImportBackupDialog` | `btn_import_json`, `input_import_json`, `btn_confirm_import` | Validates & imports JSON spools into Room DB; rejects invalid/oversized JSON | ✅ Working (added `testTagsAsResourceId` & tags) |
| 60 | `DataPrivacyCard` | `Clear Cache` -> `ClearCacheConfirmDialog` | `btn_clear_cache`, `btn_confirm_clear_cache` | Deletes temp quote PDFs & clears advisor cache + posts snackbar | ✅ Working (added `testTagsAsResourceId` & tags) |
| 61 | `DataPrivacyCard` | `Privacy Policy`, `Terms of Service`, `Online Privacy Policy` | `btn_privacy_policy`, `btn_terms_of_service`, `btn_privacy_policy_web` | Opens scrollable legal dialogs or external privacy URL | ✅ Working |
| 62 | `AboutGrowthCard` | `Rate`, `Share`, `Feedback`, `Open-Source Licenses` | `btn_rate_app`, `btn_share_app`, `btn_send_feedback`, `btn_licenses` | Opens repo/Play link, shares app link, opens GitHub issues, or shows Licenses dialog | ✅ Working (added test tags) |
| 63 | `DeveloperPreviewSection` | Expand/Collapse header | `btn_toggle_dev_section` | Expands/collapses Free/Pro preview toggles | ✅ Working |
| 64 | `DeveloperPreviewSection` | `Free Bench` / `Pro Preview` chips | `toggle_tier_free`, `toggle_tier_pro` | Switches `AppTier` at runtime via `EntitlementRepository` | ✅ Working |

---

## 6. Subscription Screen (`SubscriptionScreen.kt`) & Auth Screen (`AuthScreen.kt`)

| # | Screen / Dialog | Control / Element | Test Tag / ID | Expected Real Function | Current Code Status |
|---|---|---|---|---|---|
| 65 | `SubscriptionScreen` | TopBar Back (`<-`) | `btn_close_subscription` | Closes SubscriptionScreen overlay | ✅ Working |
| 66 | `SubscriptionScreen` | `Try Pro Features Free (Preview)` / `Switch Back` | `btn_subscription_try_preview` | Toggles `AppTier.PRO <-> AppTier.FREE` | 🔧 Improved: enabled in `foss` release too (`BuildConfig.DEBUG \|\| BuildConfig.FLAVOR == "foss"`) |
| 67 | `SubscriptionScreen` | `Monthly` / `Yearly` / `Lifetime` plan rows | `plan_monthly`, `plan_yearly`, `plan_lifetime` | Selects billing plan option & updates CTA button label | ✅ Working (added test tags) |
| 68 | `SubscriptionScreen` | `Upgrade with <Plan>` -> `UpgradeComingSoonDialog` | `btn_upgrade_plan`, `btn_enable_pro_dialog` | Opens preview/coming-soon dialog; `Enable Pro Preview` activates Pro | 🔧 Fixed: dialog confirm button now also available in `foss` release |
| 69 | `SubscriptionScreen` | `Restore Purchases` | `btn_restore_purchases` | Calls `entitlementRepository.refreshEntitlements()` and posts status snackbar | ✅ Working |
| 70 | `SubscriptionScreen` | `Manage Plan` | `btn_manage_subscription` | Opens Google Play subscriptions URL or posts fallback status | ✅ Working |
| 71 | `SubscriptionScreen` | `Terms of Service` / `Privacy Policy` | — | Opens `TermsOfServiceDialog` / `PrivacyPolicyDialog` | ✅ Working (fixed `FlowRow` button wrapping for long locales) |
| 72 | `AuthScreen` (Play) | Back, Google Sign-In, Mode Chips, Inputs, Visibility Toggle, Submit, Forgot Password, Continue Offline | `btn_auth_google`, `tab_auth_sign_in`, `tab_auth_create`, `btn_auth_submit_email`, `btn_auth_forgot_password`, `btn_auth_continue_offline` | Full Google Credential Manager + Firebase Email Auth + Local Preview fallback | ✅ Working |
