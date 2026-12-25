# Data Safety Declaration & Technical Audit — Steppybara

**Application ID:** `com.aistudio.steppybara.capywl`  
**Version:** `1.0` (`versionCode = 1`)  
**Audit Date:** December 22, 2026  
**Project Architecture:** Native Android — Kotlin + Jetpack Compose + Room (SQLite) + Health Connect + WorkManager  
*(Note: This project is **not** Expo / React Native. Zero Expo modules, zero JavaScript bundles, and zero React Native native bridges exist in this repository.)*

---

## 1. Technical Dependency & Data Flow Audit

### A. Local Storage — Room / SQLite
- **Database file:** `steppybara.db` (`androidx.room:room-runtime:2.7.0`, `androidx.room:room-ktx:2.7.0`, backed by `androidx.sqlite:sqlite-framework:2.5.0`)
- **Tables & columns:**
  - `profile`: `id`, `petName`, `goal`, `personality`, `walkTime`, `tone`, `motive`, `language`, `onboardingDone`, `createdAt`
  - `daily_steps`: `date` (`YYYY-MM-DD`), `steps`, `goal`
  - `achievements`: `key`, `unlockedAt`
  - `settings`: `key`, `value` (`isPro` [inert `"false"` stub], `notif_enabled`, `notif_hour`, `notif_minute`, `last_seen_stage`, `notif_prompted`, `equipped_accessory`, `sound_enabled`, `haptics_enabled`)
- **Off-device transfer:** **NONE.** `android:allowBackup="false"` is set in `AndroidManifest.xml`, and `backup_rules.xml` + `data_extraction_rules.xml` explicitly exclude `database`, `sharedpref`, `file`, `external`, and `root` from both `<cloud-backup>` and `<device-transfer>`.

### B. Health Connect Integration
- **Library:** `androidx.health.connect:connect-client:1.1.0`
- **Declared permission:** `android.permission.health.READ_STEPS` only
- **Queries:** `com.google.android.apps.healthdata`, `androidx.health.ACTION_SHOW_PERMISSIONS_RATIONALE`
- **Rationale activities:**
  - `PrivacyRationaleActivity` (`androidx.health.ACTION_SHOW_PERMISSIONS_RATIONALE`, Android 9–13)
  - `ViewPermissionUsageActivity` alias (`android.intent.action.VIEW_PERMISSION_USAGE` + `android.intent.category.HEALTH_PERMISSIONS`, permission `android.permission.START_VIEW_PERMISSION_USAGE`, Android 14+)
- **Operations performed:** Read-only aggregated queries (`aggregate`, `aggregateGroupByPeriod`) for `StepsRecord.COUNT_TOTAL` only (today, last 5 minutes, last 30 days).
- **Write / background / >30-day history permissions:** **NONE.**

### C. Merged Release Manifest Permissions Audit
Inspected directly from `app/build/intermediates/merged_manifest/release/processReleaseMainManifest/AndroidManifest.xml`:

| Permission | Source | Purpose | Type |
|---|---|---|---|
| `android.permission.health.READ_STEPS` | App manifest | Read aggregated step counts from Health Connect | Health Connect sensitive runtime |
| `android.permission.POST_NOTIFICATIONS` | App manifest | Optional max-1/day local walking reminder (Android 13+) | Runtime |
| `android.permission.VIBRATE` | App manifest | Subtle optional haptic feedback | Normal install-time |
| `android.permission.WAKE_LOCK` | Transitive (`androidx.work:work-runtime:2.10.0`) | WorkManager background scheduling execution | Normal install-time |
| `android.permission.ACCESS_NETWORK_STATE` | Transitive (`androidx.work:work-runtime:2.10.0`) | WorkManager internal constraint proxy (app uses **zero** network constraints) | Normal install-time |
| `android.permission.RECEIVE_BOOT_COMPLETED` | Transitive (`androidx.work:work-runtime:2.10.0`) | Re-schedule daily reminder after device reboot | Normal install-time |
| `android.permission.FOREGROUND_SERVICE` | Transitive (`androidx.work:work-runtime:2.10.0`) | Declared by WorkManager `SystemForegroundService`; app never calls `setForeground()` and defines no `FOREGROUND_SERVICE_*` subtype | Normal install-time |
| `com.aistudio.steppybara.capywl.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` | Transitive (`androidx.core`) | Internal signature-protected broadcast receiver isolation | Signature |

**Verified ABSENT from merged release manifest:**
- `android.permission.INTERNET` — **NOT present**
- `READ_EXTERNAL_STORAGE` / `WRITE_EXTERNAL_STORAGE` / `READ_MEDIA_*` — **NOT present**
- `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` / `ACCESS_BACKGROUND_LOCATION` — **NOT present**
- `ACTIVITY_RECOGNITION` — **NOT present**
- `CAMERA` / `RECORD_AUDIO` — **NOT present**
- `QUERY_ALL_PACKAGES` — **NOT present**
- `READ_HEALTH_DATA_HISTORY` / `READ_HEALTH_DATA_IN_BACKGROUND` — **NOT present**

### D. Network Activity & Third-Party SDKs
- **HTTP clients (Retrofit, OkHttp, Ktor):** **NONE** (commented out in `app/build.gradle.kts`).
- **Analytics / Crash reporting / Ads SDKs (AdMob, Firebase Analytics, Crashlytics, Sentry, etc.):** **NONE.**
- **Firebase BOM:** Previously declared unused in `app/build.gradle.kts` — **commented out** during this compliance audit.
- **External `Intent`s:**
  1. `ShareCardRenderer.kt`: `Intent.ACTION_SEND` (`image/png`) with temporary `FileProvider` URI (`cacheDir/share_cards/steppybara_moment.png`) — user-initiated only.
  2. `HealthConnectStepsProvider.kt`: `Intent.ACTION_VIEW` to Google Play page for `com.google.android.apps.healthdata` when Health Connect update/install is required, and `HealthConnectClient.ACTION_HEALTH_CONNECT_SETTINGS` to manage permissions.
- **Expo modules:** **NONE** (not an Expo/RN app).
- **Inert stub check:** `SteppyRepository.KEY_IS_PRO` (`"isPro"`) is hardcoded to `"false"` locally with zero billing SDK, zero purchases, and zero remote entitlement checks.
- **Preview Mode check:** User-accessible ephemeral UI preview (`PreviewConfig`) inside Settings never alters Room/SQLite data or Health Connect records and displays a prominent `"PREVIEW MODE · sample view only"` banner.

---

## 2. Google Play Console Data Safety Form Answers

Under Google Play's **Data safety** definition (*"collected" means transmitted off the user's device; data processed solely on-device is **not** required to be declared as collected*), Steppybara transmits **zero** user data off-device.

| Play Console Question | Recommended Answer | Justification |
|---|---|---|
| Does your app collect or share any of the required user data types? | **No** | Zero `INTERNET` permission, zero servers, zero third-party SDKs, Android cloud backup disabled (`allowBackup="false"`), all Health Connect step data processed and stored strictly on-device in Room/SQLite. User-initiated `ACTION_SEND` share cards are excluded from "sharing" when the user explicitly chooses the destination app via the Android Share Sheet. |
| Is all of the user data collected by your app encrypted in transit? | **Not applicable** (no data collected/transmitted) | No network transmission occurs. |
| Do you provide a way for users to request that their data be deleted? | **Not applicable** (no off-device data collected) | Still clearly explain in Privacy Policy & Store Listing that clearing storage or uninstalling deletes all local data immediately. |
| Are you using Health Connect APIs? | **Yes** — declare under **App Content → Health apps** | Note: Even though Data Safety is **No** (strictly on-device processing), you **MUST** still complete the **Health apps** declaration form in Play Console for `android.permission.health.READ_STEPS`. |

### Alternative Conservative Note
If Google Play Console prompts you specifically because Health Connect `READ_STEPS` is declared, confirm that **Health apps declaration** matches your Privacy Policy and state clearly in reviewer notes: *"Steppybara has no `INTERNET` permission and processes all Health Connect step counts strictly on-device in Room/SQLite with `android:allowBackup="false"`."*

---

## 3. Manual Confirmation Required Before Submission
- Verify in Play Console **App Bundle Explorer** on the final uploaded signed `.aab` that no unexpected permissions were injected by any future dependency update.
- Ensure `[REPLACE_WITH_HTTPS_PRIVACY_POLICY_URL]` hosts the exact same policy disclosed in-app.
