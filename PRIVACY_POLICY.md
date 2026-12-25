# Privacy Policy — Steppybara

**Effective Date:** December 22, 2026  
**Application Name:** Steppybara (`STEPPYBARA`)  
**Android Package / Application ID:** `com.aistudio.steppybara.capywl`  
**Version:** 1.0 (`versionCode = 1`)  
**Developer / Contact Email:** `[REPLACE_WITH_DEVELOPER_SUPPORT_EMAIL]`  
**Public Hosted Policy URL (required for Google Play Console):** `[REPLACE_WITH_HTTPS_PRIVACY_POLICY_URL]`

---

## English

### 1. Summary
Steppybara is an **offline, on-device** bilingual (English and Arabic) walking companion built with Kotlin, Jetpack Compose, Room (SQLite), and Android Health Connect.

- **No accounts or sign-in.**
- **No servers or cloud storage.**
- **No `INTERNET` permission in the Android manifest.**
- **No advertising, analytics, tracking, or telemetry SDKs.**
- **No in-app purchases or payment systems.**
- **Android Auto Backup and device transfer are explicitly disabled** (`android:allowBackup="false"`, with all domains excluded in `backup_rules.xml` and `data_extraction_rules.xml`).

### 2. Data We Access
Steppybara accesses only the minimum data needed to power its walking companion experience:

1. **Health Connect Step Counts (`android.permission.health.READ_STEPS`)**
   - **Access level:** Read-only, foreground only. Steppybara does **not** write data to Health Connect, does **not** request background health reading (`READ_HEALTH_DATA_IN_BACKGROUND`), and does **not** request extended history beyond 30 days (`READ_HEALTH_DATA_HISTORY`).
   - **What is read:** Aggregated step counts (`StepsRecord.COUNT_TOTAL`) for today, the last 5 minutes (for active walking animations while the app is open), and the last 30 days (when importing starting progress during onboarding).
   - **Why it is read:** To display your daily step total, calculate lifetime progress across 8 capybara evolution stages, evaluate permanent walking badges, and show your 7-day / 30-day step history.

2. **User-Entered Local Preferences & Companion Profile**
   - Custom capybara pet name (validated locally, 1–16 letters/numbers/spaces).
   - Chosen app language (`en` / `ar`), daily step goal (`1,000–30,000`), preferred walking window, cheer style, walking motive, companion personality, equipped visual accessory, notification toggle/time, sound toggle, and haptics toggle.

3. **Optional Notifications (`android.permission.POST_NOTIFICATIONS`)**
   - Requested only on Android 13+ when you choose to enable the gentle daily walking reminder (or send a test reminder in Settings).
   - Scheduled locally via Android `WorkManager` (at most 1 notification per day; automatically skipped if you already hit your daily goal or chose Quiet mode).
   - Notifications **never** display your step counts or health metrics.

4. **Tactile Feedback (`android.permission.VIBRATE`)**
   - Normal install-time permission used strictly for subtle optional haptic feedback (can be turned off in Settings).

### 3. How Data Is Stored
All data listed above is stored **exclusively on your device** in a private Room/SQLite database named `steppybara.db` with four tables:
- `profile`
- `daily_steps`
- `achievements`
- `settings`

Steppybara explicitly sets `android:allowBackup="false"` and excludes all storage domains (`database`, `sharedpref`, `file`, `external`, `root`) from both Android cloud backups and device-to-device transfers. Your Health Connect step history never leaves your device via backup.

### 4. Data Sharing & Export
- Steppybara **never** sells, rents, uploads, or transfers your personal or Health Connect data to the developer or any third party.
- **User-initiated Share Cards:** Only when you tap **Share**, Steppybara renders a temporary `1080×1350` PNG card locally inside the app's private cache (`cacheDir/share_cards/steppybara_moment.png`) and hands it via a zero-permission `FileProvider` to the Android system Share Sheet. The image is sent **only** to the app or recipient you personally select.

### 5. Health Connect Limited Use Disclosure
Steppybara's use of information received from Health Connect adheres to the **Health Connect Permissions policy**, including the **Limited Use requirements**:
- Step count data is used **solely** for user-facing walking companion features inside Steppybara.
- Step count data is **never** transferred to third parties, data brokers, advertising platforms, or remote servers.
- Step count data is **never** used to serve advertisements or for creditworthiness/lending.
- Humans do not read your step data (the developer has zero access to it).

### 6. Your Controls, Revoking Permissions & Data Deletion
- **Revoke Health Connect access:** Open Android **Settings → Health Connect → App permissions → Steppybara** (or tap **Settings → Health Connect → Open settings** inside Steppybara) and disable **Steps**. Steppybara gracefully handles revoked permissions and continues running without crashing.
- **Disable reminders:** Turn off **Daily reminder** in Steppybara **Settings**, or revoke notification permission in Android App Info.
- **Delete all local data:** Open Android **Settings → Apps → Steppybara → Storage & cache → Clear storage**, or uninstall the app. This permanently deletes `steppybara.db`, preferences, and any cached share card PNG. Because no server copy exists, deletion is immediate and complete.

### 7. Wellness Disclaimer
Steppybara is a wellness and motivation companion, **not** a medical device. It does not diagnose, treat, cure, or prevent any disease or medical condition. Always consult a qualified healthcare professional for medical advice.

### 8. Children's Privacy
Steppybara does not knowingly collect personal information from anyone, including children, because it operates strictly offline and transmits no data off-device.

### 9. Changes to This Policy & Contact
If this privacy policy changes in a future update, the updated version will be published at `[REPLACE_WITH_HTTPS_PRIVACY_POLICY_URL]` and reflected inside the app's **Privacy & Health Connect** screen. For questions, contact `[REPLACE_WITH_DEVELOPER_SUPPORT_EMAIL]`.

---

## العربية (Arabic Summary)

### سياسة الخصوصية — Steppybara
**تاريخ السريان:** 22 ديسمبر 2026  
**اسم التطبيق:** Steppybara (`STEPPYBARA`)  
**معرّف الحزمة:** `com.aistudio.steppybara.capywl`  
**البريد الإلكتروني للدعم:** `[REPLACE_WITH_DEVELOPER_SUPPORT_EMAIL]`

- **يعمل التطبيق دون اتصال بالإنترنت بالكامل:** لا يطلب التطبيق صلاحية `INTERNET`، ولا يحتوي على خوادم أو حسابات أو تسجيل دخول أو إعلانات أو تحليلات أو مشتريات داخل التطبيق.
- **بيانات الخطوات (`android.permission.health.READ_STEPS`):** يقرأ التطبيق مجموع الخطوات فقط وفي الواجهة من **Health Connect** (اليوم، وآخر 5 دقائق للحركة التفاعلية داخل التطبيق، وآخر 30 يوماً عند الاستيراد الأولي) لتشغيل رفيق المشي وحساب المراحل والإنجازات. لا يكتب التطبيق إلى Health Connect ولا يقرأ في الخلفية ولا يطلب سجل أكثر من 30 يوماً.
- **التخزين المحلي وإيقاف النسخ الاحتياطي:** تُحفظ جميع البيانات في قاعدة بيانات SQLite محلية (`steppybara.db`) على جهازك فقط، مع تعطيل النسخ الاحتياطي السحابي ونقل البيانات (`android:allowBackup="false"` واستبعاد جميع المجالات في `backup_rules.xml` و`data_extraction_rules.xml`).
- **الإشعارات الاختيارية (`POST_NOTIFICATIONS`):** تُطلب فقط عند تفعيل التذكير اليومي المحلي (مرة واحدة يومياً كحد أقصى، ويُتخطى عند تحقيق الهدف) ولا تتضمن الإشعارات عدد الخطوات أو أي بيانات صحية.
- **مشاركة البطاقات:** عند الضغط على **مشاركة** فقط، ينشئ التطبيق صورة PNG محلياً في الذاكرة المؤقتة (`cacheDir/share_cards/steppybara_moment.png`) ويرسلها عبر نافذة المشاركة الخاصة بالنظام إلى التطبيق الذي تختاره أنت فقط.
- **إلغاء الصلاحية وحذف البيانات:** يمكنك إلغاء صلاحية الخطوات في أي وقت من إعدادات Health Connect، وحذف جميع بياناتك المحلية فوراً عبر **إعدادات الجهاز ← التطبيقات ← Steppybara ← مساحة التخزين ← مسح التخزين** أو بإزالة التطبيق.
- **إخلاء مسؤولية العافية:** التطبيق رفيق للمشي والعافية وليس جهازاً طبياً، ولا يشخّص أو يعالج أو يمنع أي حالة طبية.
