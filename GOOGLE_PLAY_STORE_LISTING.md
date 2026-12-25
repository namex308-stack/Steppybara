# Google Play Store Listing & Console Declarations — Steppybara

> Policy reference: Google Play Metadata Policy (title ≤ 30 chars, no emojis, no promotional buzzwords like "Free"/"Best"/"#1", avoid ALL CAPS unless trademarked brand).

---

## 1. App Identity & Categorization

| Field | Value | Notes |
|---|---|---|
| **App Title (EN)** | `Steppybara` | 10 / 30 characters. Title Case recommended for Play Store listing compliance. *(Note: in-app wordmark & `strings.xml` retain stylized `STEPPYBARA` per V1 spec & unit test.)* |
| **App Title (AR)** | `Steppybara` | 10 / 30 characters. |
| **Default Language** | English (United States) — `en-US` | Add secondary translation: Arabic — `ar`. |
| **App or Game** | **App** | Wellness / step companion app. |
| **Category** | **Health & Fitness** | Matches Health Connect Activity & Fitness use case. |
| **Tags (optional)** | Fitness, Walking, Health & wellness | Select matching Play Console tags. |
| **Free or Paid** | **Free** | No monetization in V1. |
| **Contains Ads?** | **No** | Zero ad SDKs present. |
| **In-App Purchases?** | **No** | Zero billing SDKs present (`isPro` key is an inert `"false"` local flag). |
| **Contact Email** | `[REPLACE_WITH_DEVELOPER_SUPPORT_EMAIL]` | **MANUAL:** Required in Play Console. |
| **Privacy Policy URL** | `[REPLACE_WITH_HTTPS_PRIVACY_POLICY_URL]` | **MANUAL:** Must match in-app Health Connect privacy rationale. |

---

## 2. English Store Listing (`en-US`)

### Short Description (78 / 80 characters)
```
Offline walking companion that evolves your capybara with real Health Connect.
```

### Full Description (under 4,000 characters)
```
Meet Steppybara — a calm, offline walking companion that turns your everyday steps into a cozy journey with your own virtual capybara.

Every real step you take via Android Health Connect helps your capybara grow through 8 permanent evolution stages — with no penalties, no guilt, and no pressure. Rest days are always welcome.

Key Features:
• Real step syncing via Health Connect (read-only access to Steps, including up to 30 days of starting history on setup).
• 8 permanent evolution stages and unlockable companion accessories that never go backwards.
• Interactive weekly & monthly step streak graph and calendar heatmap.
• Calm, encouraging messages tailored to your chosen cheer style and capybara personality.
• Permanent walking milestone badges and 1080×1350 share cards created locally when you choose to share.
• Full bilingual support: English (LTR) and Arabic (RTL) with crisp Western numerals (0–9).
• Optional gentle daily reminder (at most once per day, skipped whenever you already hit your daily goal).
• Preview Mode inside Settings to safely explore poses, scenes, and stages without changing your real step data.

Built for Privacy:
• 100% offline — Steppybara does not require an account, internet connection, or cloud service.
• No ads, no subscriptions, no analytics, and no tracking.
• All step counts and settings stay strictly on your device (Android cloud backup is disabled).
• You can revoke Health Connect access anytime in Settings or delete all local data by clearing app storage or uninstalling.

Health Connect Requirement:
Automatic step syncing requires Health Connect on Android 9 (API 28) or higher. On unsupported devices or when access is declined, Steppybara safely remains at 0 steps without blocking the app.

Wellness Disclaimer:
Steppybara is a general wellness and walking motivation companion, not a medical device. It does not diagnose, treat, cure, or prevent any medical condition. Always consult a qualified healthcare professional for medical advice.
```

---

## 3. Arabic Store Listing (`ar`)

### Short Description (72 / 80 characters)
```
رفيق مشي بدون إنترنت يطوّر صديقك الكابيبارا بخطواتك من Health Connect.
```

### Full Description (under 4,000 characters)
```
تعرّف على Steppybara — رفيق مشي هادئ يعمل دون اتصال بالإنترنت، يحوّل خطواتك اليومية إلى رحلة لطيفة مع صديقك الكابيبارا.

كل خطوة حقيقية تُسجّل عبر Health Connect تساعد صديقك الكابيبارا على النمو عبر 8 مراحل تطور دائمة — بدون عقوبات أو لوم أو ضغط. أيام الراحة مرحّب بها دائماً.

أبرز المزايا:
• مزامنة حقيقية للخطوات عبر Health Connect (صلاحية قراءة الخطوات فقط، بما يشمل استيراد آخر 30 يوماً عند الإعداد).
• 8 مراحل تطور دائمة وإكسسوارات لطيفة تُفتح مع تقدمك ولا تعود للخلف أبداً.
• مخطط أسبوعي وشهري تفاعلي وتقويم لمتابعة إيقاع المشي.
• رسائل تشجيع لطيفة تناسب أسلوبك وشخصية صديقك الكابيبارا.
• إنجازات دائمة وبطاقات مشاركة بدقة 1080×1350 تُنشأ محلياً فقط عند الضغط على مشاركة.
• دعم كامل للغتين العربية (RTL) والإنجليزية (LTR) مع أرقام واضحة (0–9).
• تذكير يومي هادئ واختياري (مرة واحدة يومياً كحد أقصى ويُتخطى عند تحقيق هدفك).
• وضع المعاينة داخل الإعدادات لاستكشاف الوضعيات والمشاهد والمراحل بأمان دون تغيير بيانات خطواتك الحقيقية.

مصمم للخصوصية:
• يعمل 100% دون اتصال بالإنترنت — لا يحتاج إلى حساب أو تسجيل دخول أو خوادم.
• بدون إعلانات، بدون اشتراكات، بدون تحليلات أو تتبع.
• جميع بيانات الخطوات والإعدادات تبقى على جهازك فقط (النسخ الاحتياطي السحابي معطّل).
• يمكنك إلغاء صلاحية Health Connect في أي وقت من الإعدادات وحذف جميع البيانات المحلية بمسح مساحة التخزين أو إزالة التطبيق.

متطلب Health Connect:
تتطلب مزامنة الخطوات التلقائية توفر Health Connect على أجهزة Android 9 (API 28) فأحدث. في الأجهزة غير المدعومة أو عند رفض الصلاحية، يستمر التطبيق بأمان عند 0 خطوة.

إخلاء مسؤولية العافية:
تطبيق Steppybara هو رفيق للمشي والعافية العامة وليس جهازاً طبياً، ولا يقوم بتشخيص أو علاج أو منع أي حالة طبية.
```

---

## 4. Health Apps Declaration (Play Console → App Content → Health apps)

Select the following in Google Play Console:
- **Health and fitness → Activity and fitness:** **CHECKED**
- All other health, medical, and human subjects research checkboxes: **UNCHECKED**

### Justification Text for `android.permission.health.READ_STEPS` (Steps)
Copy and paste this accurate justification into Play Console:
> Steppybara is an offline, wellness-focused walking companion. It requests read-only foreground access to Health Connect Steps (`StepsRecord.COUNT_TOTAL`) strictly to: (1) display the user's daily step progress toward their personal goal, (2) detect active walking within the last 5 minutes while the app is open to animate the virtual capybara companion, (3) optionally import up to the last 30 days of step history once during onboarding to establish starting progress, and (4) calculate lifetime steps across 8 evolution stages, weekly/monthly history charts, and walking milestone badges. Steppybara does not write to Health Connect, does not read in the background, does not request >30-day history permissions, has no `INTERNET` permission, disables Android Auto Backup, and never transmits, sells, or shares step data with any server or third party.

---

## 5. Content Rating (IARC), Target Audience & App Access

### IARC Content Rating Questionnaire Preparation
- **Category:** Utility, Productivity, Communication, or Other (Consumer Health/Fitness companion).
- **Violence / Sexual Content / Profanity / Drugs / Gambling:** **No** to all.
- **User-generated content / Social interaction / Chat:** **No** (no accounts, no feeds, no comments; Share Card uses OS Share Sheet).
- **Shares user physical location:** **No**.
- **Digital purchases:** **No**.
- **Expected rating:** **Everyone** / **PEGI 3** / **USK 0** *(actual rating is issued only after completing the Play Console questionnaire — MANUAL)*.

### Target Audience & Content
- **Recommended age group:** **13–15, 16–17, and 18+** (or **18+** to keep Health Connect and Families policy review straightforward; do **not** target under-13 unless completing full Google Play Families Policy & Teacher Approved review).
- **Appeal to children:** Because the app features a cute illustrated capybara, review Play Console's *"Could your store listing unintentionally appeal to children?"* carefully and verify your Health Connect & target audience selection matches your intended audience.
- **Note:** Zero ads, zero tracking, zero data collection already helps safeguard compliance.

### App Access (Play Console Reviewer Instructions)
- **All functionality available without special access / login:** **Yes** (no login or credentials required).
- **Reviewer Note:** *"No login is required. Steppybara works offline with Health Connect (`READ_STEPS` only). You may skip Health Connect permission during onboarding to explore the app safely at 0 steps, or enable Settings → Preview Mode to inspect animated poses, evolution stages, and scenes without altering real step data."*

---

## 6. Required Graphic Asset Specifications

| Asset | Dimensions | Format & Limits | Status |
|---|---|---|---|
| **App Icon (Store)** | **512 × 512 px** | 32-bit PNG (with alpha), max 1 MB; no corner rounding or drop shadow (Play applies mask). | **MANUAL** — export a dedicated 512×512 PNG from original launcher artwork (`app/src/main/res/drawable/ic_launcher_custom.png` is currently 192×192 px) |
| **Feature Graphic** | **1024 × 500 px** | JPEG or 24-bit PNG (no alpha), max 15 MB. | **MANUAL** — create before submission |
| **Phone Screenshots** | Min 2, max 8 screenshots; 16:9 or 9:16; each side **320–3840 px** (recommended **1080 × 1920** or **1080 × 2400**) | JPEG or 24-bit PNG (no alpha). Capture real app screens: Welcome Hero, Today, Evolution, Journey graph, Arabic RTL Today, Share Card. | **MANUAL** — capture from device/emulator |
| **7-inch & 10-inch Tablet Screenshots** | Optional (recommended because `MainActivity` supports `NavigationRail` at `maxWidth >= 600.dp`) | 16:9 or 9:16, 1080–7680 px. | **MANUAL** (optional) |
| **Promo Video** | Optional YouTube URL | Public or unlisted. | Optional |
