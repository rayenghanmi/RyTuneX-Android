# Changelog

All notable changes to **RyTuneX for Android** are documented in this file.

## [v2.0.0] - 2026-11-28

### Added
- **Optimization Score & System Health Gauge**: Added `OptimizationScoreEngine` and `OptimizationScoreDetailsSheet` to score System Tuning, Hardware & Battery Health, Memory & Storage, and Debloat Posture out of 100 with actionable one-tap recommendations.
- **Battery Health, Cycle Counter & Universal Telemetry**: Added `BatteryHealthManager` and `BatteryHealthSheet` supporting Samsung EFS cycle counters (`mSavedBatteryUsage`), calibrated BSOH/ASOC & first activation dates, Linux kernel `sysfs` `uevent` nodes, Xiaomi BMS (`MF_02`, `CC`), Android 14+ Health HAL, and universal AOSP Coulomb / `BatteryStats` capacity estimation with raw register inspection.
- **Wakelock & Drain Spotter**: Added `WakelockSpotterEngine` and `WakelockSpotterSheet` to audit active CPU wake locks, wakeup alarms, rogue background drainers, force-stop actions, and `WAKE_LOCK` permission revocation via Shizuku.
- **Per-App Permission Manager (AppOps)**: Added `RyTuneXAppOpsEngine` and `AppOpsSheet` (`cmd appops get/set/reset`) with category filter pills, one-tap *Cut Background Drain*, batch reset, and granular AppOps toggles accessible directly from Debloat cards and app inspect dialogs.
- **Quick Boost Quick Settings Tile**: Added `QuickBoostTileService` for one-tap background memory compaction and storage cache cleanup from the Android Quick Settings shade.
- **Android 12–17 Deep Tuning & Verification**:
  - Device-aware Adaptive Intelligence Profiles (`AdaptiveOptimizer`) with post-apply verification reports.
  - New tuning controls for render resolution scaling (`wm size`), cached apps freezer, GPU rendering profiling disable, background process compaction, smart idle maintenance, userspace reaper, background Wi-Fi/BLE scan throttling, window blur/transparency toggles, full system maintenance, and deep cache & diagnostic cleanup.
- **Tweak Information & Safety Badges**: Added `TweakRegistry` and `TweakDetailsSheet` across all optimizations with safety badges, mechanism explanations, shell commands, benefits, trade-offs, and OEM notes.
- **Pure AMOLED Pitch Black Mode**: Added pure `#000000` AMOLED dark theme option in Settings alongside Material You dynamic colors.

### Changed
- **Material 3 Expressive UI Overhaul**: Introduced press-morphing expressive buttons, `BloomShape` and `SquircleShape` per-element icon containers, directional transitions, determinate wavy download progress, and `WavyLoadingIndicator` refresh animations across Optimize, Debloat, Settings, Battery Health, and Wakelock & Drain Spotter.
- **Android 16+ Target & Predictive Back**: Updated `compileSdk` and `targetSdk` to `36` with `enableOnBackInvokedCallback="true"` and Compose BOM `2025.05.01`.
- **Brand Identity & Build Hardening**: Updated the app logo, added `proguard-rules.pro` for R8 minification/shrinking, and updated GitHub release workflow to source release notes directly from `CHANGELOG.md`.

### Fixed
- **Battery Health Percentage Calculation**: Prevented stale/stuck hardware SOH registers (`>= 99%`) from overriding real measured capacity degradation (`actualCapacity / designCapacity`).
- **Refresh Indicator Consistency**: Added `WavyLoadingIndicator` loading states to Battery Health (`Refresh` & `Re-query Nodes`) and Wakelock & Drain Spotter (`Refresh`) with a minimum spin window on tap.

---

## [v1.0.2] - 2026-10-21

### Added
- **Markdown Release Notes Rendering**: Added `MarkdownContent` parser and renderer for rich GitHub release notes inside `AppUpdateDialog`.
- **Seamless In-App Update Flow**: Implemented improved uninstall-then-install update handling in `AppUpdateManager` and tuned Gradle daemon settings for faster builds.
- **Release Signing & Shrinking**: Configured release keystore signing (`KEYSTORE_FILE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`) and enabled `isShrinkResources = true` in `app/build.gradle.kts`.

### Changed
- **Cold Boot Performance**: Removed blocking startup animation, improving cold boot time by 66.8%.
- **Release Workflow**: Hardened `.github/workflows/release.yml` changelog quoting and artifact packaging.

---

## [v1.0.1] - 2026-10-19

### Added
- **Expressive Alert Dialogs**: Introduced `ExpressiveAlertDialog` with Material 3 edge margins across Dashboard, Debloat, Optimizations, Settings, and Update dialogs.

### Changed
- **Typography**: Changed default application font family to **Google Sans** (`Regular`, `Medium`, `Bold`).

### Fixed
- **Debloat Preset Import & Batch Execution**: Ignored packages not present on the device during preset import and prevented batch operations from aborting on missing packages.

---

## [v1.0.0] - 2026-10-18

### Added
- **Initial Release of RyTuneX for Android**: Zero-root system tuning and debloating engine powered by Shizuku (`ADB UID 2000`).
- **Dashboard & Live Telemetry**: Real-time monitoring for CPU load, core frequency, RAM usage, battery temperature/level, and display refresh rate, plus one-tap Adaptive Intelligence Profiles (*Extreme Gaming*, *Battery Saver*, *RyTuneX Balanced*, *Reset to Stock*).
- **System Optimizations**: Hardware display refresh rate locking (60Hz–144Hz+), animation scaling, touch latency boost, window blur toggles, Vulkan (`skiavk`) & 2D HWUI acceleration, Private Encrypted DNS, Aggressive Doze, NAND `fstrim`, ZRAM compaction, ART runtime compilation, and Phantom Process Killer bypass.
- **Universal Debloater (UAD Next-Gen)**: Offline-bundled 1,500+ package database with live GitHub updates, safety tiers (*Recommended*, *Advanced*, *Expert*, *Unsafe*), freeze/uninstall/restore controls, and preset export/import.
- **Privileged Shell & Settings**: Interactive `UID 2000` console with diagnostic presets, Material You dynamic theming, telemetry polling interval controls, OEM default rollback, and in-app GitHub release updater.
