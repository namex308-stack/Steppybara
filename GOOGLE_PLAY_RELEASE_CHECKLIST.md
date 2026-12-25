# Google Play Release & Verification Checklist — Steppybara V1

**Application ID:** `com.aistudio.steppybara.capywl` *(confirm final ID before first upload — permanent once published on Google Play!)*  
**Version:** `1.0` (`versionCode = 1`)  
**SDK Targets:** `minSdk = 26`, `targetSdk = 37` (Android 17), `compileSdk = 37`  
*(Official Google Play requirement as of August 31, 2026: new apps and updates must target **Android 16 / API 36 or higher**. Targeting API 37 exceeds API 36.)*

---

## 1. Pre-Upload Technical & Build Checks

- [ ] **Application ID finalized:** Decide whether to keep `com.aistudio.steppybara.capywl` or switch to your own domain package (e.g., `com.<yourdomain>.steppybara`) **before** uploading the first AAB.
- [ ] **Version incremented properly:** `versionCode = 1`, `versionName = "1.0"` (increment `versionCode` on every subsequent Play upload).
- [ ] **Production upload keystore created (NEVER commit to git):**
  ```bash
  keytool -genkey -v -keystore my-upload-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload
  ```
- [ ] **Environment variables set for signing** (matches `app/build.gradle.kts`):
  - `KEYSTORE_PATH` (defaults to `${rootDir}/my-upload-key.jks`)
  - `STORE_PASSWORD`
  - `KEY_PASSWORD`
  - `keyAlias` is configured as `upload`
- [ ] **Google Play App Signing enrolled** in Play Console (recommended/required for new apps).
- [ ] **Optional R8 optimization decision:** `isMinifyEnabled = false` currently keeps release builds simple and avoids obfuscation issues. If you enable `isMinifyEnabled = true` later, add verified keep rules in `app/proguard-rules.pro` and upload `mapping.txt` to Play Console.
- [ ] **64-bit compliance verified:** Verify ABIs inside the generated AAB/APK include `arm64-v8a` (and `x86_64`) for every bundled `.so` file (no 32-bit-only `.so` libraries).
- [ ] **No debug artifacts / secrets:** Verify no `.env` file, no test API keys, no debug signing key used for the release AAB.

### Exact Production AAB Build Command
```bash
KEYSTORE_PATH=/absolute/path/to/my-upload-key.jks \
STORE_PASSWORD=your_store_password \
KEY_PASSWORD=your_key_password \
./gradlew :app:bundleRelease
```
Output location: `app/build/outputs/bundle/release/app-release.aab`

---

## 2. Physical Device Installation & Core Functionality QA

> Run on at least one physical **Android 14+** device (built-in Health Connect) and one **Android 9–13** device (Health Connect APK from Play Store) if possible.

### Installation & Upgrade
- [ ] Clean install of release-signed build succeeds on physical Android device.
- [ ] Adaptive launcher icon displays cleanly without clipping or green Android default background.
- [ ] Edge-to-edge layout renders properly around notch/cutout, status bar, and gesture nav bar.
- [ ] App launches directly into Welcome Hero (`STEPPYBARA`) with smooth animations and no crash.

### Health Connect Real Step Verification
- [ ] Fresh onboarding shows Health Connect permission step (`Connect your steps`) with clear read-only explanation.
- [ ] Clicking **Privacy policy** link inside the Android Health Connect system dialog launches `PrivacyRationaleActivity` (both Android 9–13 `ACTION_SHOW_PERMISSIONS_RATIONALE` and Android 14+ `VIEW_PERMISSION_USAGE`).
- [ ] Granting `READ_STEPS` imports up to last 30 days of **real** steps (uses `aggregateGroupByPeriod` with `StepsRecord.COUNT_TOTAL` to avoid double counting across sources).
- [ ] Today's step count updates accurately when returning from background (`ON_RESUME`) and on pull-to-refresh.
- [ ] Walking briefly updates recent steps and triggers running/walking pose states naturally.
- [ ] **Permission denied flow:** Tapping *Maybe later* or denying in Health Connect lets the user complete onboarding safely at 0 steps, and Today shows the friendly `"Step access is off"` card with both **Allow step access** and **Open settings**.
- [ ] **Revoked permission flow:** Revoke **Steps** in Android Health Connect settings while app is backgrounded, return to Steppybara → no crash, `hasReadPermission()` updates to `false`, previously saved local steps remain safe (monotonic merge), card offers re-grant & Health Connect Settings.
- [ ] **Unsupported / missing Health Connect:** Test on API 26–27 emulator/device (or Android 9–13 without HC APK) → `UPDATE_REQUIRED` shows **Install Health Connect** Play Store link; `UNAVAILABLE` shows safe `"Health Connect unavailable · showing 0 steps"` pill.

### Offline Operation & Room/SQLite Persistence
- [ ] Turn on **Airplane Mode** → launch app, complete onboarding, switch tabs, view Journey chart/heatmap, switch languages, open Settings, edit pet name/goal, export Share Card PNG → **everything works with zero errors**.
- [ ] Force-stop and relaunch app → profile, daily steps, achievements, language, goal, accessory, sound/haptics, and notification preferences all persist in `steppybara.db`.
- [ ] Verify monotonic rule: step counts recorded for a given day never decrease on re-sync or timezone/DST shift.
- [ ] Verify backup exclusion: `adb shell bmgr backupnow com.aistudio.steppybara.capywl` confirms backup is disabled (`allowBackup="false"`).
- [ ] Verify Clear Storage / uninstall deletes all local data cleanly.

### Arabic RTL & Bilingual QA
- [ ] Switch language to **العربية** on Welcome Hero, Today, and Settings.
- [ ] Verify layout mirrors correctly (RTL), back/forward arrows mirror (`Icons.AutoMirrored`), and IBM Plex Sans Arabic font renders cleanly without clipping.
- [ ] Verify numbers display with **Western digits (`0–9`)** across Today, Evolution, Journey graph/heatmap, and Share Card PNG.
- [ ] Verify exported `1080×1350` Arabic Share Card has proper BiDi text ordering (`StaticLayout` with `TextDirectionHeuristics.RTL`).

### Notifications, Audio & Haptics
- [ ] Post-onboarding notification prompt appears once (unless Quiet tone selected).
- [ ] Granting `POST_NOTIFICATIONS` on Android 13+ schedules daily `WorkManager` reminder at chosen time; **Send test reminder** in Settings posts notification cleanly.
- [ ] Denying `POST_NOTIFICATIONS` causes no crash and leaves reminders gracefully inactive.
- [ ] Notification body never reveals exact step counts or health data.
- [ ] Selecting **Quiet** cheer style cancels scheduled WorkManager reminders.
- [ ] Sound & Haptics toggles in Settings persist and silence chimes/vibrations when turned off; audio respects device Silent/Vibrate mode.

### Stability & Adaptive Layouts
- [ ] Rotate device / test foldable or tablet width (`≥ 600dp`) → switches cleanly from `NavigationBar` to `NavigationRail` with centered readable width.
- [ ] Test large system font scale (`130%–200%`) → scrollable privacy dialog (`SimpleInfoDialog`) and main screens do not clip critical actions.
- [ ] Test **Preview Mode** toggle on/off → banner clearly displays `"PREVIEW MODE · sample view only"`, real Room data stays untouched when exited.
- [ ] Verify Share Card export opens Android Share Sheet cleanly with zero storage permission prompts.

---

## 3. Google Play Console Mandatory Policies & Testing Rules

- [ ] **Host `PRIVACY_POLICY.md`** on a public, active **HTTPS** URL (no login, no PDF-only gate) and enter it in Play Console **App content → Privacy policy**.
- [ ] **Complete Data safety form** using `DATA_SAFETY_DECLARATION.md` (**No** data collected/shared off-device).
- [ ] **Complete Health apps declaration** using `GOOGLE_PLAY_STORE_LISTING.md` (Activity and fitness + `READ_STEPS` justification).
- [ ] **Complete Content rating (IARC)**, **Target audience**, **Ads (`No`)**, **App access (no login)**, and **News/Government/Financial** declarations.
- [ ] **Upload Store Listing text & graphic assets** (512×512 icon, 1024×500 feature graphic, ≥ 2 phone screenshots).
- [ ] **Personal Developer Account Closed Testing Requirement** *(official policy: https://support.google.com/googleplay/android-developer/answer/14151465)*:
  - Applies to **new personal developer accounts created after November 13, 2023**.
  - Run a **Closed test** (Internal testing does **not** count) with **at least 12 testers opted in continuously for at least 14 consecutive days**.
  - After completing the 14-day window, apply for Production access from the Play Console Dashboard.
- [ ] **Play Console Pre-launch Report:** After uploading AAB to Internal/Closed testing, review Play Console Pre-launch report crashes, ANRs, accessibility, and permission flags before promoting to Production.
- [ ] **Future DB migration note:** `SteppyDatabase` currently uses `exportSchema = false` (acceptable for `version = 1`). Before introducing schema `version = 2+`, enable `exportSchema = true` with a Room schema location and explicit `Migration` objects.
