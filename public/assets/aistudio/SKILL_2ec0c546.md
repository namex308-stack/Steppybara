---
name: steppybara-builder
description: Comprehensive production engineering skill for STEPPYBARA (Expo + TypeScript Strict + Health Connect + SQLite + Reanimated + Bilingual EN/AR RTL + Google Play 2026 Compliance).
---

# STEPPYBARA — Production Engineering & Google Play Compliance Skill

Use this skill for every phase of **STEPPYBARA** (`SPEC.md`). Follow the phase rules strictly: never add unrequested features, never launch heavy Android emulators on low-RAM machines, and verify all checks before stopping after each phase.

---

## 1. Verified 2026 Tech Stack & Exact Libraries

Install compatible versions via `npx expo install` (Expo SDK 53+ with React Native New Architecture enabled by default):

| Layer | Packages | Purpose & Notes |
| :--- | :--- | :--- |
| **Core & Routing** | `expo`, `expo-router`, `react-native-safe-area-context`, `react-native-screens`, `expo-constants`, `expo-linking` | File-based navigation (`(onboarding)/`, `(tabs)/`, modals) |
| **Health Data** | `react-native-health-connect` (v4+), `expo-build-properties` | **Note:** `expo-health-connect` is deprecated; `react-native-health-connect` v4+ includes its own Expo config plugin |
| **Local Storage & State** | `expo-sqlite`, `zustand` | 100% offline SQLite DB + lightweight reactive UI state |
| **Animation & Graphics** | `react-native-reanimated`, `expo-image`, `expo-haptics`, `react-native-svg` | 60fps UI-thread animations, WebP caching, SVG evolution scenes |
| **Bilingual & Fonts** | `i18next`, `react-i18next`, `expo-localization`, `expo-font`, `@expo-google-fonts/inter`, `@expo-google-fonts/ibm-plex-sans-arabic` | Full EN/AR support + runtime RTL flip |
| **Sharing & Notifications** | `react-native-view-shot`, `expo-sharing`, `expo-notifications`, `expo-updates` | 1080x1350 local Share Card + max 1 daily local reminder |
| **Testing** | `jest`, `jest-expo`, `@testing-library/react-native`, `@types/jest` | Fast CLI unit & component testing without emulator |

---

## 2. `app.config.ts` & Android Manifest Setup (Critical)

Configure `app.config.ts` so `npx expo prebuild` generates a Google-Play-compliant `AndroidManifest.xml`:
1. **SDK Versions (`expo-build-properties`):**
   - `minSdkVersion: 28` (Android 9+)
   - `compileSdkVersion: 35`
   - `targetSdkVersion: 35`
2. **Plugins:**
   - `"expo-router"`
   - `"react-native-health-connect"`
   - `["expo-build-properties", { "android": { "minSdkVersion": 28, "compileSdkVersion": 35, "targetSdkVersion": 35 } }]`
3. **Minimal Permissions Only:**
   - `android.permission.health.READ_STEPS`
   - `android.permission.health.READ_HEALTH_DATA_HISTORY` (required on Android 14+ to read the 30-day historical step baseline during onboarding O6)
   - Do **NOT** declare `WRITE_STEPS`, background health read, location, contacts, or any other health data types.
4. **Android 14+ Health Connect Privacy Rationale Activity:**
   - Register the intent filters `androidx.health.ACTION_SHOW_PERMISSIONS_RATIONALE` and `android.intent.action.VIEW_PERMISSION_USAGE` (with category `android.intent.category.HEALTH_PERMISSIONS`) pointing to your local privacy explanation route so Android 14+ system settings can open your rationale screen.

---

## 3. Google Play Health Apps Policy & Approval Checklist (2026 Rules)

To pass Google Play review on the first submission without rejection:
1. **Play Console Health Apps Declaration:**
   - Complete the **Health apps declaration** form on the **App content** page in Google Play Console (separate from Data Safety).
   - Declare **Activity & Fitness (Steps)** only.
   - Note: Health Connect approval in Play Console takes up to 7 days, plus 5–7 business days for server whitelist propagation (updated Mondays). Test locally using a debug/development build where Health Connect allows developer testing.
2. **Data Safety Form Alignment:**
   - Declare that step data is read **on-device only**, stored locally in SQLite, **never transmitted off-device**, and **never shared with third parties**.
3. **Mandatory Store Listing Disclaimer (First Paragraph):**
   - Google Play requires non-regulated wellness apps to place this disclaimer prominently in the **first paragraph** of the store description AND inside the app's **About** screen:
     - EN: *"STEPPYBARA is a wellness companion, not a medical device. It does not diagnose, treat, cure, or prevent any medical condition. Always consult a healthcare professional for medical advice."*
     - AR: *"تطبيق STEPPYBARA هو رفيق للمشي والعافية وليس جهازاً طبياً، ولا يقوم بتشخيص أو علاج أو منع أي حالة طبية. استشر طبيباً مختصاً دائماً للحصول على المشورة الطبية."*
4. **Public Privacy Policy URL:**
   - Must be a live public webpage (not a PDF), matching identically across Play Console, inside Settings > Privacy, and on the landing page.

---

## 4. Core Architecture & Pure Domain Rules (`src/core/`)

Keep `src/core/` 100% pure TypeScript (zero `react-native` or `expo-sqlite` imports) so Jest runs in < 2 seconds:

1. **Timezone & DST-Safe Day Keys (`src/core/steps.ts`):**
   - Always format local date keys using local calendar fields (`YYYY-MM-DD`), never UTC `toISOString().slice(0, 10)`, so midnight rollovers and DST changes never shift steps across days.
2. **Monotonic Step Rule:**
   - `mergeDailySteps(existing, incoming) => Math.max(0, existing, Math.floor(incoming))`
   - A day's recorded steps and lifetime total (`SUM(daily_steps.steps)`) **never decrease**.
3. **Health Connect Aggregation (`src/health/healthConnect.ts`):**
   - Always use `aggregateRecord({ recordType: 'Steps', timeRangeFilter })` rather than summing raw `readRecords` manually, so Health Connect automatically deduplicates phone + smartwatch sources.
   - Handle all 4 `getSdkStatus()` states gracefully:
     - `SDK_AVAILABLE` -> normal read/request flow
     - `SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED` -> show friendly button opening `market://details?id=com.google.android.apps.healthdata`
     - `SDK_UNAVAILABLE` -> fallback to `0` steps (`sleep_a` pose) without crashing
     - Permission denied -> show friendly card + `openHealthConnectSettings()` button
4. **Pose Priority Order (`src/core/pose.ts`):**
   1. `stepsToday >= goal` -> `'flex'`
   2. `stepsDeltaLast5Min > 40` -> alternate `'run_a'` / `'run_b'` every `350ms` (`"Zoomin'"`)
   3. `stepsToday >= goal * 0.4` -> `'walk'`
   4. `stepsToday === 0` -> `'sleep_a'` (`"Chillin'"`)
   5. `hourOfDay >= 22 || hourOfDay < 6` -> `'lying_leaf'`
   6. Personality idle: `calm -> 'idle_stand'`, `playful -> 'shy'`, `brave -> 'idle_big'`, `sleepy -> 'sleep_b'`.
5. **Evolution Thresholds (`src/core/stages.ts`):**
   - Stage 1: `0` (Little Pebble / حصاة صغيرة, scale `0.85`)
   - Stage 2: `25,000` (Curious Walker / ماشٍ فضولي, scale `0.90`)
   - Stage 3: `100,000` (Park Stroller / متنزّه, scale `0.95`)
   - Stage 4: `250,000` (Happy Trotter / خطّاء مرِح, scale `1.00`)
   - Stage 5: `500,000` (Trail Hiker / متجوّل الدروب, scale `1.04`)
   - Stage 6: `1,000,000` (Strong Strider / ماشٍ قوي, scale `1.08`)
   - Stage 7: `2,000,000` (Trailblazer / رائد الدروب, scale `1.12`)
   - Stage 8: `5,000,000` (Legend of the Path / أسطورة الدروب, scale `1.15`)

---

## 5. UI, Bilingual RTL & Token Discipline

- **Tokens (`src/theme/tokens.ts`):** Cream `#F7F1E6`, Ink `#1A1A1A`, Muted `#7A7266`, Gold `#A8873A`, Green `#4C9A5F`, Pill `#111111` (radius `999`). Zero hex literals outside `tokens.ts`.
- **RTL Layouts:** Use `marginStart`, `marginEnd`, `paddingStart`, `paddingEnd`, `start`, `end`. When toggling EN/AR in Settings: save to SQLite `profile` first, call `I18nManager.allowRTL(true)` + `I18nManager.forceRTL(lang === 'ar')`, then reload app (`Updates.reloadAsync()` or root remount).
- **Numbers:** Format with `new Intl.NumberFormat(lang === 'ar' ? 'ar-EG-u-nu-latn' : 'en-US')` to keep Western digits (`0-9`) in both languages.
- **Asset Fallback:** Static map of all 13 `.webp` files in `assets/capybara/` with automatic fallback to `idle_stand.webp` if any asset is missing.
