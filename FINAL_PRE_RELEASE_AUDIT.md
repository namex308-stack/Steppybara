# STEPPYBARA — Final Pre-Release Engineering Audit

**Application ID:** `com.aistudio.steppybara.capywl`  
**Version:** `1.0` (`versionCode = 1`)  
**SDK Targets:** `minSdk = 26`, `targetSdk = 37`, `compileSdk = 37`  
**Architecture:** Kotlin + Jetpack Compose + Room (`steppybara.db`) + Health Connect (`1.1.0`) + WorkManager (`2.10.0`)  
**Audit Date:** 2026-12-25  
**Scope:** Full source, manifest, dependency, persistence, localization, release build, and Google Play readiness inspection. Confirmed defects were fixed surgically and verified by re-running the full JVM/Robolectric test suite and release packaging.

---

## Executive Summary & Verdict Matrix

| # | Audit Area | Verdict | Notes |
|---|---|---|---|
| 1 | Health Connect as sole authoritative step source | **PASS** | `HealthConnectStepsProvider` is the sole `StepsProvider`; `PreviewConfig` is strictly an ephemeral UI getter overlay. |
| 2 | Accelerometer strictly visual-only (never adds steps) | **PASS** | `LiveMotionTracker` only updates `motionActivity` & `currentPose`; never writes to `daily_steps`, `todaySteps`, or `lifetimeSteps`. |
| 3 | `MotionCadenceAnalyzer` false positives/negatives, lifecycle & battery | **PASS** *(Fixed)* | Confirmed 2-bump false positives, `System.currentTimeMillis()` clock vulnerability, and `SENSOR_DELAY_GAME` overhead fixed and re-tested. |
| 4 | Health Connect permissions, 30-day import, dedup, revocation, API 28–34+ | **PASS** *(Code)* / **MANUAL** *(Device)* | Read-only `READ_STEPS`, `aggregate`/`aggregateGroupByPeriod` (`Period.ofDays(1)`), Android 9–13 + 14+ rationale handlers, safe fallback. Live HC IPC requires real device. |
| 5 | Room persistence, lifetime totals, evolution stages, migration safety | **PASS** | Monotonic `mergeDailyStepMap`, `steppybara.db` v1 (`profile`, `daily_steps`, `achievements`, `settings`). Must enable `exportSchema = true` before v2+. |
| 6 | All 8 evolution stages permanent & non-regressing | **PASS** | `Stages.ALL` (0 → 5,000,000), monotonic step merge, `OnConflictStrategy.IGNORE` achievements, persistent `last_seen_stage`. |
| 7 | Notification permission & WorkManager behavior | **PASS** *(Fixed)* / **MANUAL** *(Device)* | Fixed `MainViewModel.dismissNotifPrompt(false)` failing to disable `notif_enabled` and cancel WorkManager. Real OS alarm/channel delivery requires device QA. |
| 8 | Arabic RTL, Western `0–9` digits, localization, accessibility, responsive UI | **PASS** | RTL `LayoutDirection`, local Cairo/IBM Plex fonts, `Locale.US` / `ar-EG-u-nu-latn` digits, `NavigationRail` at `>= 600.dp`. Minor small Gold contrast note logged below. |
| 9 | Manifest, `INTERNET` absence, backup rules, `FileProvider`, dependencies | **PASS** | Zero `INTERNET`, `allowBackup="false"`, full domain exclusions, cache-only `FileProvider`, clean dependency tree (no Firebase/Ads/HTTP). |
| 10 | Release signing, permanent `applicationId`, `targetSdk`, AAB generation | **BLOCKED** *(Signing)* / **PASS** *(Compile & Bundle)* | `packageReleaseBundle` & `lintVitalRelease` (`No issues found.`) succeed; `:app:signReleaseBundle` is blocked in CI/container without production keystore & passwords. |
| 11 | Google Play privacy, Health Apps Declaration & Data Safety readiness | **PASS** *(Fixed Docs)* / **MANUAL** *(Console)* | Fixed broken asset reference in `GOOGLE_PLAY_STORE_LISTING.md`; Privacy Policy URL/email placeholders, Store graphics, and Play Console forms remain manual. |

---

## Automated Verification & Build Evidence (Post-Fix)

| Check | Command / Tool | Result | Exact Evidence |
|---|---|---|---|
| **Unit + Robolectric Integration Tests** | `./gradlew :app:testDebugUnitTest` | **PASS** | **39 tests run, 0 skipped, 0 failures, 0 errors** (`ExampleRobolectricTest`: 1, `ExampleUnitTest`: 1, `SteppyCoreTest`: 16, `SteppyIntegrationTest`: 21). |
| **Release Vital Lint** | `./gradlew :app:lintVitalRelease` | **PASS** | `app/build/intermediates/lint_vital_intermediate_text_report/release/lintVitalReportRelease/lint-results-release.txt` → `No issues found.` |
| **Release Bundle Packaging (unsigned)** | `./gradlew :app:packageReleaseBundle` | **PASS** | `BUILD SUCCESSFUL`; produced `app/build/intermediates/intermediary_bundle/release/packageReleaseBundle/intermediary-bundle.aab` (contains `classes.dex`, `classes2.dex`, `classes3.dex`, `AndroidManifest.xml`, and `libandroidx.graphics.path.so` across `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`). |
| **Signed Release AAB** | `./gradlew :app:bundleRelease` | **BLOCKED** | Fails strictly at `:app:signReleaseBundle` because `/app/applet/my-upload-key.jks` and `KEYSTORE_PATH` / `STORE_PASSWORD` / `KEY_PASSWORD` are not provisioned in the container. |
| **Applet Compile Check** | `compile_applet` | **PASS** | `Build succeeded - the applet is compiled` |
| **Merged Release Manifest** | `./gradlew :app:processReleaseMainManifest` | **PASS** | Inspected `app/build/intermediates/merged_manifest/release/processReleaseMainManifest/AndroidManifest.xml`. |
| **Merged Runtime Dependencies** | `./gradlew :app:dependencies --configuration releaseRuntimeClasspath` | **PASS** | Verified zero Firebase, Ads, Analytics, Retrofit, OkHttp, Ktor, or Coil artifacts in release classpath. |

---

## Confirmed Defects Found & Fixed During Audit

### Defect 1 (Requirement 7 — FAIL → FIXED): Declining Post-Onboarding Notification Prompt Left Reminders Active
- **Where:** `app/src/main/java/com/example/viewmodel/MainViewModel.kt` (`runOnboarding30DayImport` lines 548–555; `dismissNotifPrompt` lines 627–642).
- **Evidence:** `runOnboarding30DayImport()` eagerly persisted `NotificationPrefs(enabled = savedProfile.tone != CheerTone.QUIET)` and called `ReminderScheduler.schedule(...)` **before** showing `NotificationPromptDialog`. Previously, `dismissNotifPrompt(accepted: Boolean)` only updated Room and WorkManager inside `if (accepted)`. When the user tapped **Maybe later**, dismissed the dialog (`onDismissRequest`), or denied `POST_NOTIFICATIONS`, `notif_enabled` remained `"true"` in Room and `steppybara_daily_reminder` remained `ENQUEUED` in `WorkManager`. On Android 8–12 (API 26–32, where `POST_NOTIFICATIONS` does not exist), reminders would still fire; on Android 13+, Settings falsely showed the Daily Reminder toggle enabled.
- **Fix Applied:** Updated `MainViewModel.dismissNotifPrompt(accepted: Boolean)` (`MainViewModel.kt:627-640`) to always write `notificationPrefs.copy(enabled = accepted)` to Room and invoke `ReminderScheduler.schedule(...)` (which calls `wm.cancelUniqueWork("steppybara_daily_reminder")` when `enabled == false`).
- **Verification Added:** Added Robolectric integration test `SteppyIntegrationTest.dismissNotifPromptFalseDisablesPrefsAndCancelsWorkManagerAndMotionNeverAddsSteps` (`SteppyIntegrationTest.kt:682-763`) asserting `runOnboarding30DayImport()` enqueues `steppybara_daily_reminder`, and `dismissNotifPrompt(false)` sets `notif_enabled = false` in Room and cancels the WorkManager job.

### Defect 2 (Requirement 3 — FAIL → FIXED): `MotionCadenceAnalyzer` 2-Bump False Positives, Wall-Clock Jump Risk & `SENSOR_DELAY_GAME` Overhead
- **Where:** `app/src/main/java/com/example/health/LiveMotionTracker.kt` (`MotionCadenceAnalyzer` lines 21–107; `LiveMotionTracker` lines 113–191).
- **Evidence:**
  1. `MotionCadenceAnalyzer` required only `recentPeaks.size >= 2` with no minimum cadence floor, causing casual 2-bump events (e.g., picking up a phone and putting it down within 2.6 s) to trigger `WALKING`, and 2 sharp jolts `250 ms` apart to trigger `RUNNING`.
  2. `LiveMotionTracker` passed wall-clock `System.currentTimeMillis()` into the analyzer; backward NTP/timezone/manual clock shifts could make `timestampMs < lastPeakTimestampMs`, deadlocking peak detection and preventing `stillTimeoutMs` expiration.
  3. `SENSOR_DELAY_GAME` (~50 Hz) combined with `alpha = 0.8f` created a ~2 Hz high-pass cutoff (attenuating gentle ~1.5 Hz walking while waking the sensor ~3× more often than necessary for 1–4 Hz human cadence).
- **Fix Applied:**
  1. Required `minWalkPeaks = 3`, `minWalkCadenceStepsPerSec = 0.95f`, and `minRunPeaks = 4` (`LiveMotionTracker.kt:22-33, 94-114`), plus safe reset on backward `timestampMs` jumps (`LiveMotionTracker.kt:55-58, 79-92`).
  2. Tuned `gravityAlpha = 0.85f` and switched `LiveMotionTracker` to `SensorManager.SENSOR_DELAY_UI` (~16 Hz) with monotonic `SystemClock.elapsedRealtime()` and explicit `synchronized(lock)` thread synchronization (`LiveMotionTracker.kt:120-191`).
- **Verification Added:** Added `SteppyCoreTest.motionCadenceAnalyzerRejectsTwoBumpFalsePositivesAndClockRewinds` (`SteppyCoreTest.kt:290-346`) covering 2-bump pickup false positives, 2-jolt running false positives, sparse <0.95 Hz taps, gentle 1.25 Hz walking (no false negative), and clock rewind recovery.

### Defect 3 (Requirement 11 — FAIL → FIXED): Broken Play Store Asset Reference in `GOOGLE_PLAY_STORE_LISTING.md`
- **Where:** `GOOGLE_PLAY_STORE_LISTING.md:138`.
- **Evidence:** Line 138 instructed exporting the 512×512 Play Store icon from non-existent `app/src/main/res/drawable/ic_steppybara_fullbleed_1797955242611.jpg`. Inspection of `app/src/main/res/drawable/` and `file app/src/main/res/drawable/ic_launcher_custom.png` confirmed `ic_launcher_custom.png` is `192 × 192 px` RGBA PNG.
- **Fix Applied:** Updated `GOOGLE_PLAY_STORE_LISTING.md:138` to reference `app/src/main/res/drawable/ic_launcher_custom.png` (`192×192 px`) accurately and specify generating/exporting a dedicated `512×512 px` master asset before Play submission.

---

## Detailed Audit Findings (Requirements 1–11)

### 1. Health Connect as Sole Authoritative Source for Real Step Counts — **PASS**
- **Code Evidence:**
  - `app/src/main/java/com/example/health/StepsProvider.kt`: Defines the single `StepsProvider` abstraction (`getSdkStatus`, `requiredPermissions`, `hasReadPermission`, `readTodaySteps`, `readLast5MinutesSteps`, `readLastDaysSteps`).
  - `app/src/main/java/com/example/health/HealthConnectStepsProvider.kt:20-137`: The only concrete `StepsProvider` implementation instantiated in `MainActivity.kt:85`. Uses `HealthConnectClient.aggregate` and `aggregateGroupByPeriod` with `StepsRecord.COUNT_TOTAL` only.
  - `app/src/main/java/com/example/viewmodel/MainViewModel.kt:70-75, 140-189, 360-428, 557-568`: Real step ingestion occurs exclusively inside `refreshHealthStatusAndSteps` and `runOnboarding30DayImport` via `stepsProvider`. `PreviewConfig` only affects computed `display*` properties (`displayTodaySteps`, `displayLifetimeSteps`, `displayStageProgress`, etc.) and never mutates `todaySteps`, `lifetimeSteps`, or `SteppyRepository`.
  - No `Sensor.TYPE_STEP_COUNTER` or `Sensor.TYPE_STEP_DETECTOR` references exist anywhere in the codebase.

### 2. Accelerometer Used Only for Visual Motion Classification (Never Adds Steps) — **PASS**
- **Code Evidence:**
  - `app/src/main/java/com/example/health/LiveMotionTracker.kt:113-191`: `LiveMotionTracker` passes `MotionActivityState` (`STILL`, `WALKING`, `RUNNING`) exclusively to `onMotionChanged`.
  - `app/src/main/java/com/example/viewmodel/MainViewModel.kt:205-209, 231-242`: `onMotionChanged` is `::updateMotionActivity`, which updates only `motionActivity` and `currentPose` via `PoseResolver.resolveSynchronizedPose(...)`. It never reads or writes `todaySteps`, `lifetimeSteps`, `dailyEntries`, or `repository`.
- **Test Evidence:** Verified by `SteppyIntegrationTest.dismissNotifPromptFalseDisablesPrefsAndCancelsWorkManagerAndMotionNeverAddsSteps` (`SteppyIntegrationTest.kt:753-761`).

### 3. `MotionCadenceAnalyzer` Inspection & Testing — **PASS** *(Fixed)*
- **False Positives:** Mitigated by `walkPeakThreshold = 2.0f`, `minPeakIntervalMs = 210L`, `minWalkPeaks = 3`, `minWalkCadenceStepsPerSec = 0.95f`, and `minRunPeaks = 4` with `runCadenceStepsPerSec = 2.25f` (`LiveMotionTracker.kt:22-33, 94-114`).
- **False Negatives:** `gravityAlpha = 0.85f` prevents excessive attenuation of gentle walking (~1.25 Hz) while isolating gravity drift (`SteppyCoreTest.kt:324-334`). *Note:* Peak capture records the threshold-crossing sample amplitude rather than local peak maxima, so `highImpactAmplitude` (`5.2f`) mainly acts as a secondary check behind `runCadenceStepsPerSec` (`2.25f`); this does not block running detection by cadence.
- **Lifecycle Safety:** `MainActivity.kt:99-115` starts tracking strictly on `ON_RESUME`, stops on `ON_PAUSE` and `DisposableEffect.onDispose`, and `MainViewModel.onCleared()` (`MainViewModel.kt:244-247`) also calls `motionTracker.stop()`. `LiveMotionTracker.start()`/`stop()` guard `isListening`, cancel `timeoutJob`, unregister the `SensorEventListener`, and synchronize state with `lock`.
- **Battery Consumption:** Sensor runs **only in the foreground** while `MainActivity` is resumed, uses `SensorManager.SENSOR_DELAY_UI` (~16 Hz), and performs pure arithmetic on a bounded `ArrayDeque`.

### 4. Health Connect Permissions, 30-Day Import, Dedup, Revoked Recovery, Android 9–14+ — **PASS** *(Code)* / **MANUAL** *(Device)*
- **Permissions (`AndroidManifest.xml:5, 14-19, 44-63`):** Declares only `android.permission.health.READ_STEPS`. Does **not** declare `READ_HEALTH_DATA_HISTORY`, `READ_HEALTH_DATA_IN_BACKGROUND`, or any write permission.
- **Android 9–13 & 14+ Compatibility:**
  - Android 9–13 (`ACTION_SHOW_PERMISSIONS_RATIONALE`): `PrivacyRationaleActivity` (`AndroidManifest.xml:44-51`, `PrivacyRationaleActivity.kt:44-122`).
  - Android 14+ (`VIEW_PERMISSION_USAGE` + `HEALTH_PERMISSIONS` + `START_VIEW_PERMISSION_USAGE`): `<activity-alias android:name="ViewPermissionUsageActivity">` (`AndroidManifest.xml:54-63`).
  - Package visibility (`<queries>`): `com.google.android.apps.healthdata` and `ACTION_SHOW_PERMISSIONS_RATIONALE` (`AndroidManifest.xml:14-19`).
  - SDK status handling: `AVAILABLE`, `UPDATE_REQUIRED` (routes to Play Store for Health Connect), and `UNAVAILABLE` (safe 0-step mode) in `HealthConnectStepsProvider.kt:24-30`, `OnboardingScreen.kt:563-600`, `TodayScreen.kt:468-563`, `SettingsScreen.kt:718-782`.
- **30-Day Import & Duplicate Prevention:** `HealthConnectStepsProvider.readLastDaysSteps(days)` (`lines 79-110`) clamps `days` to `1..30`, calls `aggregateGroupByPeriod` (`Period.ofDays(1)`) on `StepsRecord.COUNT_TOTAL` (which Health Connect deduplicates across multiple step sources by priority/overlap), and updates today with `readTodaySteps()` via `StepEngine.mergeDailySteps`.
- **Revoked Permission Recovery:** `MainActivity.kt:102-103` re-checks `refreshHealthStatusAndSteps()` on every `ON_RESUME`. If permission is revoked (`hasReadPermission() == false`), it skips queries safely without crashing, preserves existing Room history monotonically (`mergeDailyStepMap`), and surfaces the recovery card on `TodayScreen.kt:468-513` (**Allow step access** + **Open settings**).
- **MANUAL Verification Required:** Live Health Connect SDK IPC, multi-source deduplication against Google Fit/Samsung Health, and OS permission revocation dialogs cannot run in JVM/Robolectric without a physical Android 9–13 device and Android 14+ device.

### 5. Room Persistence, Lifetime Step Calculations, Evolution Stages & Migration Safety — **PASS**
- **Database Schema (`data/Entities.kt`, `data/SteppyDao.kt`, `data/SteppyDatabase.kt`):** `steppybara.db` (`version = 1`) stores 4 tables: `profile` (`id = 1`), `daily_steps` (`date` PK, `steps`, `goal`), `achievements` (`key` PK, `unlockedAt`), and `settings` (`key` PK, `value`).
- **Lifetime Steps:** `StepEngine.computeLifetime(entries)` (`StepEngine.kt:37-38`) sums `max(0, entry.steps).toLong()` across all `daily_steps` rows (`Long` prevents 32-bit overflow).
- **Migration Safety (Observation):** `SteppyDatabase` (`SteppyDatabase.kt:15-16`) sets `version = 1, exportSchema = false` with no destructive fallback (`fallbackToDestructiveMigration` is NOT used). This is safe for v1 initial release; **before shipping schema `version = 2+`**, set `exportSchema = true`, configure a Room schema directory, and provide explicit `Migration(1, 2)` objects so user history is preserved.

### 6. All Eight Evolution Stages Permanent & Non-Regressing — **PASS**
- **Code Evidence:**
  - `core/Stages.kt:4-18`: Defines all 8 stages (`1: 0`, `2: 25,000`, `3: 100,000`, `4: 250,000`, `5: 500,000`, `6: 1,000,000`, `7: 2,000,000`, `8: 5,000,000`).
  - `core/StepEngine.kt:33-34` & `data/SteppyRepository.kt:156-169`: `mergeDailySteps(existing, incoming) = max(0, max(existing, incoming))` guarantees persisted daily steps never decrease and lifetime steps are monotonically non-decreasing.
  - `data/SteppyDao.kt:41-42` & `data/SteppyRepository.kt:171-185`: Achievements use `OnConflictStrategy.IGNORE` and are never deleted.
  - `core/Accessories.kt`: All 8 accessory unlocks track `currentStage.number`.
- **Test Evidence:** Verified by `SteppyCoreTest.stageThresholdsMatchSpecBoundaries`, `SteppyCoreTest.accessoriesUnlockProgressivelyAcrossStages1To8`, and `SteppyIntegrationTest.roomRepositoryEnforcesMonotonicMergeAndIsProStub`.

### 7. Notification Permission Handling & WorkManager Behavior — **PASS** *(Fixed)* / **MANUAL** *(Device)*
- **Manifest & Runtime Permission:** `POST_NOTIFICATIONS` declared (`AndroidManifest.xml:8`). Requested via `ActivityResultContracts.RequestPermission()` only on `Build.VERSION.SDK_INT >= TIRAMISU` inside `NotificationPromptDialog` (`Modals.kt:332-365`) and `SettingsScreen` (`SettingsScreen.kt:138-160, 391-395, 478-485`). `DailyReminderWorker.doWork()` (`DailyReminderWorker.kt:54-60`) checks `POST_NOTIFICATIONS` before calling `notify(...)`.
- **WorkManager Policy & Privacy:** `ReminderScheduler.schedule()` (`DailyReminderWorker.kt:121-152`) enqueues unique `PeriodicWorkRequest` (`24` hours, `ExistingPeriodicWorkPolicy.UPDATE`) and cancels when `!prefs.enabled || tone == CheerTone.QUIET`. `DailyReminderWorker` skips when `!onboardingDone`, `!prefs.enabled`, `tone == QUIET`, or `todaySteps >= profile.goal`. Notification body (`DailyReminderWorker.kt:154-177`) contains zero step numbers or health metrics.
- **Confirmed Fix:** `MainViewModel.dismissNotifPrompt(false)` now cancels WorkManager and stores `enabled = false`.
- **Non-Blocking Observation:** In `SettingsScreen.kt:387-395`, if a user permanently denies `POST_NOTIFICATIONS` on Android 13+, toggling Daily Reminder ON calls `notifPermLauncher.launch(...)` which silently returns `granted = false` without opening OS App Notification Settings. Switch accurately stays OFF (no crash, no false state).
- **MANUAL Verification Required:** Verify real `PeriodicWorkRequest` delivery, notification channel strings, and Doze/reboot (`RECEIVE_BOOT_COMPLETED`) behavior on physical Android 8–12 and Android 13+ devices.

### 8. Arabic RTL, Western `0–9` Digits, Localization, Accessibility & Responsive Layouts — **PASS**
- **RTL & Bilingual Typography:** `SteppybaraTheme` (`Theme.kt:54-70`) sets `LocalLayoutDirection` to `LayoutDirection.Rtl` when `language.isRtl` (`AppLanguage.AR`) and applies bundled local TTF fonts (`cairo` + `ibm_plex_sans_arabic` for Arabic; `outfit` + `plus_jakarta_sans` for English in `Type.kt:12-42`). `icons.AutoMirrored` icons are used for back/forward arrows and walking/navigation cues (`OnboardingScreen.kt:42-43`, `SettingsScreen.kt:42`, `TodayScreen.kt:24-25`, `JourneyScreen.kt:30-31`, `MainActivity.kt:24-25`). `StepStreakChartCard` wraps its Canvas in `LocalLayoutDirection provides LayoutDirection.Ltr` (`StepStreakChart.kt:238`) for chronological touch scrubbing.
- **Western `0–9` Digits:** `StepEngine.formatNumber` (`StepEngine.kt:131-137`) forces `Locale.US`; `TodayScreen.kt:121`, `JourneyScreen.kt:84`, and `SettingsScreen.kt:418, 468` use `ar-EG-u-nu-latn` / `Locale.US` for dates, times, and day numbers. `ShareCardRenderer.kt:215-268` uses `StaticLayout` with `TextDirectionHeuristics.RTL` for Arabic BiDi mixing.
- **Responsive Layouts & Accessibility:**
  - `MainActivity.kt:289-395` switches from `NavigationBar` to `NavigationRail` at `maxWidth >= 600.dp`, with `enableEdgeToEdge()` and `safeDrawingPadding()`.
  - Screens constrain content width (`widthIn(max = 560.dp)` / `600.dp`), support vertical scrolling + `imePadding()`, and maintain `>= 48.dp` touch targets on `IconButton`, `PillButton` (`heightIn(min = 52.dp)`), `SecondaryPillButton` (`heightIn(min = 48.dp)`), heatmap day cells (`heightIn(min = 48.dp)`), and chart toggle pills (`heightIn(min = 48.dp)`).
- **Non-Blocking Observations:**
  1. `SteppyColors.Gold` (`#B87B1E`) on `#FAF6EE`/`#FFFDF9` has a contrast ratio of ~3.25:1 — compliant for large text/icons (`>= 3.0:1`), though below 4.5:1 on small `labelSmall`/`labelMedium` accents (`TodayScreen.kt:611`, `EvolutionScreen.kt:353`, `AchievementsScreen.kt:112`).
  2. `JourneyScreen.kt:82` computes `val today = remember { LocalDate.now() }` once per composition; if the app stays open across midnight while remaining on Journey, switching tabs or reopening updates it.
  3. `SteppyIntegrationTest.kt:75` emits a Kotlin deprecation warning on `createComposeRule()` (`v2.createComposeRule` available in newer Compose Test API).

### 9. `AndroidManifest.xml`, `INTERNET` Absence, Backup Configuration, `FileProvider` & Dependencies — **PASS**
- **Merged Release Manifest (`app/build/intermediates/merged_manifest/release/processReleaseMainManifest/AndroidManifest.xml`):**
  - `android.permission.INTERNET` is **ABSENT**.
  - Declared permissions: `READ_STEPS`, `POST_NOTIFICATIONS`, `VIBRATE`, plus WorkManager transitive permissions (`WAKE_LOCK`, `ACCESS_NETWORK_STATE`, `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE` — note app never calls `setForeground()` or starts foreground services) and signature-level `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`.
  - Zero storage (`READ_EXTERNAL_STORAGE`, `READ_MEDIA_*`), location, camera, microphone, `ACTIVITY_RECOGNITION`, or `QUERY_ALL_PACKAGES` permissions.
- **Backup Disabled:** `android:allowBackup="false"`, `android:fullBackupContent="@xml/backup_rules"`, `android:dataExtractionRules="@xml/data_extraction_rules"` (`AndroidManifest.xml:22-24`); both XML files exclude `database`, `sharedpref`, `file`, `external`, and `root`.
- **`FileProvider` Security:** `authorities="${applicationId}.fileprovider"`, `exported="false"`, `grantUriPermissions="true"` (`AndroidManifest.xml:66-74`), backed by `res/xml/file_paths.xml` exposing only `<cache-path name="share_cards" path="share_cards/" />`. `ShareCardRenderer.kt:71-86` grants only `FLAG_GRANT_READ_URI_PERMISSION`.
- **Dependencies (`app/build.gradle.kts`, verified via `releaseRuntimeClasspath`):** Only Kotlin/Coroutines, Compose BOM (`2026.06.01`) + Material3 (`1.4.0`), Activity/Core/Lifecycle, Room (`2.7.0`), Health Connect (`1.1.0`), and WorkManager (`2.10.0`). Unused template libraries (Firebase, Retrofit, OkHttp, Coil, Navigation, Location, CameraX) are commented out.

### 10. Release Signing, Permanent `applicationId`, `targetSdk` Compliance & AAB Generation — **BLOCKED** *(Signing Only)*
- **Permanent `applicationId`:** `com.aistudio.steppybara.capywl` (`app/build.gradle.kts:16`). Confirmed in merged manifest (`package="com.aistudio.steppybara.capywl"`).
- **SDK Targets:** `minSdk = 26`, `targetSdk = 37`, `compileSdk = 37` (`app/build.gradle.kts:13, 17-18`). Exceeds Google Play's API 36 requirement.
- **R8 / ProGuard & ABI Check:** `isMinifyEnabled = false` (`app/build.gradle.kts:46`). Unsigned intermediary AAB built cleanly via `./gradlew :app:packageReleaseBundle` and includes `arm64-v8a`, `armeabi-v7a`, `x86`, and `x86_64` variants of `libandroidx.graphics.path.so` (64-bit compliant).
- **Why Signing is BLOCKED:** `app/build.gradle.kts:28-34` reads `KEYSTORE_PATH` (default `${rootDir}/my-upload-key.jks`), `STORE_PASSWORD`, `KEY_PASSWORD`, and `keyAlias = "upload"`. No production `.jks` keystore or signing passwords exist in the build container, so `./gradlew :app:bundleRelease` failed specifically at `:app:signReleaseBundle`.

### 11. Google Play Privacy, Health Apps Declaration & Data Safety Readiness — **PASS** *(Docs Fixed)* / **MANUAL** *(Play Console)*
- **Privacy Policy (`PRIVACY_POLICY.md`) & In-App Rationale (`PrivacyRationaleActivity.kt`, `CopyDeck.kt`):** Accurately disclose read-only foreground `READ_STEPS`, 30-day onboarding import, offline-only Room storage, `allowBackup="false"`, zero `INTERNET`, Share Card `FileProvider` flow, and clear-storage/uninstall deletion.
- **Data Safety (`DATA_SAFETY_DECLARATION.md`):** Aligns with zero off-device transmission (`Does your app collect or share any of the required user data types? -> No`) and notes mandatory Health Apps Declaration for `READ_STEPS`.
- **Store Listing & Metadata (`GOOGLE_PLAY_STORE_LISTING.md`):** Title `Steppybara` (10/30 chars, compliant), short/full EN + AR descriptions ready, IARC/App Access notes ready, and broken icon source reference fixed (`line 138`).
- **Remaining Placeholders (`MANUAL`):** Replace `[REPLACE_WITH_DEVELOPER_SUPPORT_EMAIL]` and `[REPLACE_WITH_HTTPS_PRIVACY_POLICY_URL]` in `PRIVACY_POLICY.md` and `GOOGLE_PLAY_STORE_LISTING.md` before hosting/submitting.

---

## Manual Verification Required (Physical Device / Play Console)

1. **Physical Android 9–13 & Android 14+ Devices (Health Connect):**
   - Verify Health Connect permission dialog, **Privacy policy** rationale link (`PrivacyRationaleActivity` & `ViewPermissionUsageActivity`), 30-day historical step import, live foreground sync on `ON_RESUME` and pull-to-refresh, and non-crashing recovery after revoking `READ_STEPS` in OS Health Connect settings.
2. **Accelerometer Visual Motion on Real Device:**
   - Walk and jog with phone in pocket/hand while `TodayScreen` is open; confirm smooth `STILL -> WALKING -> RUNNING -> STILL` transitions without false triggers when picking up or setting down the phone.
3. **Notifications & WorkManager on Android 8–12 and Android 13+:**
   - Confirm declining the post-onboarding prompt does **not** fire reminders on Android 8–12, granting schedules daily reminders cleanly, **Quiet** tone cancels reminders, and tapping a notification opens `MainActivity`.
4. **Backup Exclusion & Arabic RTL Spot-Check:**
   - Run `adb shell bmgr backupnow com.aistudio.steppybara.capywl` to confirm backup exclusion (`allowBackup="false"`), inspect 1080×1350 Arabic Share Card via Share Sheet, and verify tablet (`>= 600.dp`) `NavigationRail` + large font scaling (`130%–200%`).

---

## Exact Remaining Steps Required to Publish the Application

1. **Finalize & Generate Production Signing Keystore (do not commit to git):**
   ```bash
   keytool -genkey -v -keystore my-upload-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload
   ```
2. **Build the Signed Release AAB:**
   ```bash
   KEYSTORE_PATH=/absolute/path/to/my-upload-key.jks \
   STORE_PASSWORD=<store_password> \
   KEY_PASSWORD=<key_password> \
   ./gradlew :app:bundleRelease
   ```
   Verify output at `app/build/outputs/bundle/release/app-release.aab` and confirm `applicationId` (`com.aistudio.steppybara.capywl`) before first upload (permanent on Google Play).
3. **Host Privacy Policy over Public HTTPS:**
   - Replace `[REPLACE_WITH_DEVELOPER_SUPPORT_EMAIL]` and `[REPLACE_WITH_HTTPS_PRIVACY_POLICY_URL]` in `PRIVACY_POLICY.md` and publish at a public, non-login HTTPS URL.
4. **Prepare Required Google Play Graphic Assets:**
   - Export a clean **512 × 512 px** 32-bit PNG store icon (do not upscale the 192×192 `ic_launcher_custom.png` — export from master artwork).
   - Create a **1024 × 500 px** Feature Graphic (JPEG or 24-bit PNG, no alpha).
   - Capture **2–8 real device phone screenshots** (e.g., 1080×1920 or 1080×2400) covering English & Arabic RTL screens (and optional 7"/10" tablet screenshots).
5. **Complete Physical-Device QA:**
   - Execute all items in `GOOGLE_PLAY_RELEASE_CHECKLIST.md` Section 2 on at least one Android 14+ device and one Android 9–13 device with Health Connect.
6. **Complete Google Play Console Declarations:**
   - Enter Store Listing (`en-US` & `ar` from `GOOGLE_PLAY_STORE_LISTING.md`), Privacy Policy URL, **Data safety** form (`DATA_SAFETY_DECLARATION.md`), **Health apps** declaration (`Activity and fitness` + `READ_STEPS` justification), **IARC Content Rating**, **Target Audience**, **Ads (`No`)**, and **App Access (`No login required`)**.
7. **Complete Testing Track & Promote to Production:**
   - Upload `app-release.aab` to **Closed testing** (if using a personal developer account created after Nov 13, 2023, run a Closed test with **≥ 12 opted-in testers for ≥ 14 consecutive days** per Google Play policy), review the Play Console Pre-launch report, then apply for and submit to **Production**.
