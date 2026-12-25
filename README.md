<div align="center">
  <img src="docs/assets/hero-banner.png" alt="Steppybara — Offline Bilingual Walking Companion for Android" width="100%" />

  <h1>Steppybara (STEPPYBARA)</h1>
  <p>
    <strong>Offline, privacy-first English &amp; Arabic walking companion for Android powered by Health Connect and Room.</strong>
  </p>

  <p>
    <a href="https://namex308-stack.github.io/Steppybara/">Live Showcase (GitHub Pages)</a> •
    <a href="docs/assets/steppybara-demo.mp4">Watch Walkthrough Video (MP4)</a> •
    <a href="https://namex308-stack.github.io/Steppybara/privacy.html">Privacy Policy</a> •
    <a href="FINAL_PRE_RELEASE_AUDIT.md">Pre-Release Audit</a>
  </p>
</div>

---

## About Steppybara

**Steppybara** is a calm, offline-first **Android step counter and virtual pet walking companion** built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Room (SQLite)**, and **Android Health Connect**. Designed for people who want gentle daily movement without subscriptions, ads, accounts, or cloud tracking, Steppybara turns real steps into permanent progress with an expressive capybara companion that evolves across **8 non-regressing stages** (0 to 5,000,000 lifetime steps).

Fully localized in **English and Arabic (complete RTL layout)** with consistent Western numerals (`0–9`), Steppybara reads daily and 30-day step totals strictly from Health Connect (`READ_STEPS`, foreground only) and uses the phone's accelerometer solely for smooth real-time Walk, Run, and Rest animations—never fabricating or adding steps. With **zero `INTERNET` permission** and `allowBackup="false"`, every step, badge, keepsake, and preference stays privately on your device.

**Keywords:** `android`, `kotlin`, `jetpack-compose`, `material-3`, `health-connect`, `step-counter`, `pedometer`, `walking-app`, `virtual-pet`, `capybara`, `fitness-tracker`, `offline-first`, `privacy-first`, `room-database`, `workmanager`, `arabic-rtl`, `bilingual`, `localization`, `wellness`, `accessibility`

---

## How to Use Steppybara (Walkthrough)

<div align="center">
  <a href="docs/assets/steppybara-demo.mp4" title="Open full 1280x720 MP4 walkthrough video">
    <img src="docs/assets/steppybara-demo.gif" alt="Steppybara 4-step interactive walkthrough animation" width="760" />
  </a>
  <p>
    <em>Animated walkthrough built from Steppybara's UI screens, palette, and artwork. <a href="docs/assets/steppybara-demo.mp4">Click to view or download the 1280×720 MP4 video</a>.</em>
  </p>
</div>

1. **Connect Health Connect Offline** — Pick **English** or **Arabic (full RTL)**, name your companion, set your daily goal (`1,000–30,000` steps), and grant read-only `READ_STEPS` permission to import up to 30 days of existing step history into your local Room database.
2. **Walk & Watch Real-Time Poses** — Steppybara's `MotionCadenceAnalyzer` listens to your accelerometer *strictly* for smooth Walk / Run / Rest companion animations while open, never fabricating or adding steps. **Health Connect** remains the sole authoritative step source.
3. **Celebrate Milestones** — Hitting `100%` of your daily step goal or unlocking a new evolution stage triggers multi-beat elastic bounce animations alongside celebratory confetti ribbons, stars, and halo bursts. Export a `1080×1350` bilingual Share Card offline via Android's `FileProvider` Share Sheet.
4. **Explore 30-Day Heatmap & 8 Permanent Stages** — View your 7-day bar chart, 30-day activity heatmap, streaks, and equip permanent keepsake accessories as lifetime steps grow from `0` to `5,000,000`.

---

## App Screens

| Onboarding (`EN / AR`) | Today Hub | Evolution & Keepsakes | 30-Day Journey |
| :---: | :---: | :---: | :---: |
| <img src="docs/assets/screen-onboarding.png" alt="Bilingual Onboarding" width="210" /> | <img src="docs/assets/screen-today.png" alt="Today Screen with Celebration" width="210" /> | <img src="docs/assets/screen-evolution.png" alt="Evolution Stages & Keepsakes" width="210" /> | <img src="docs/assets/screen-journey.png" alt="30-Day Journey & Heatmap" width="210" /> |

---

## 8 Permanent Evolution Stages

Unlocked stages and keepsake accessories are stored permanently in local Room SQLite (`steppybara.db`) and **never regress**.

| Stage | Name | Lifetime Steps | Permanent Unlock |
| :---: | :--- | ---: | :--- |
| 1 | **Little Pebble** | `0` | Natural (starting companion) |
| 2 | **Curious Walker** | `25,000` | **Sprout** keepsake |
| 3 | **Park Stroller** | `100,000` | **Yuzu** keepsake |
| 4 | **Happy Trotter** | `250,000` | **Blossom** keepsake |
| 5 | **Trail Hiker** | `500,000` | **Scarf** keepsake |
| 6 | **Strong Strider** | `1,000,000` | **Gold Halo** keepsake |
| 7 | **Trailblazer** | `2,000,000` | **Starlight** keepsake |
| 8 | **Legend of the Path** | `5,000,000` | **Crown** keepsake |

---

## Privacy & Engineering Architecture

- **Authoritative Step Source:** Android Health Connect (`android.permission.health.READ_STEPS`, foreground only; no background reads, no writes, no history > 30 days).
- **Zero Internet Permission:** `INTERNET` is absent from `AndroidManifest.xml`. Zero cloud servers, accounts, analytics, or ads.
- **Backup Disabled by Default:** `android:allowBackup="false"` with explicit exclusion rules in `backup_rules.xml` and `data_extraction_rules.xml`.
- **Visual-Only Accelerometer:** `LiveMotionTracker` + `MotionCadenceAnalyzer` classify cadence for animation poses only and never increment step totals.
- **Bilingual RTL & Accessibility:** Complete English and Arabic localization with RTL mirroring, consistent Western numerals (`0–9`), `48dp` interactive touch targets, Reduce Motion support, and TalkBack semantics.
- **Local Tech Stack:** Kotlin, Jetpack Compose, Material 3, Room (KSP), Health Connect Client, WorkManager, Robolectric unit tests (`minSdk = 26`, `targetSdk = 37`, `applicationId = com.aistudio.steppybara.capywl`).

---

## Build, Test & GitHub Pages

### Clone & Run Tests Locally

```bash
gh repo clone namex308-stack/Steppybara
cd Steppybara

# Run JVM unit & Robolectric Compose integration tests
./gradlew :app:testDebugUnitTest

# Build debug APK
./gradlew assembleDebug

# Build release Android App Bundle (requires upload keystore env vars)
./gradlew bundleRelease
```

### Enable the GitHub Pages Website (`/docs`)

The complete landing site (`docs/index.html`, `docs/styles.css`, `docs/privacy.html`) and all media assets (`docs/assets/*`) live in the `/docs` folder:

1. Push this repository to `namex308-stack/Steppybara`.
2. Open **Settings → Pages** in the GitHub repository.
3. Under **Build and deployment**, set **Source** to **Deploy from a branch**.
4. Select branch **`main`** and folder **`/docs`**, then click **Save**.
5. Your live site and hosted privacy policy will publish at:
   - Showcase: `https://namex308-stack.github.io/Steppybara/`
   - Privacy Policy: `https://namex308-stack.github.io/Steppybara/privacy.html`
