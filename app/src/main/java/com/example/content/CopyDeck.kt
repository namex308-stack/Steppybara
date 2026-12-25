package com.example.content

import com.example.core.AppLanguage
import com.example.core.CheerTone
import com.example.core.MoodState
import com.example.core.Personality
import com.example.core.StepEngine
import com.example.core.WalkMotive
import com.example.core.WalkTime

data class Strings(
    val brand: String,
    val tagline: String,
    val navToday: String,
    val navEvolution: String,
    val navJourney: String,
    val navAchievements: String,
    val continueBtn: String,
    val backBtn: String,
    val skipBtn: String,
    val doneBtn: String,
    val saveBtn: String,
    val shareBtn: String,
    val closeBtn: String,
    val allowAccessBtn: String,
    val installHealthConnectBtn: String,
    val openSettingsBtn: String,
    // Onboarding
    val langTitle: String,
    val langSubtitle: String,
    val meetTitle: String,
    val meetSubtitle: String,
    val quizQ1: String,
    val quizQ2: String,
    val quizQ3: String,
    val quizQ4: String,
    val quizQ5: String,
    val nameTitle: String,
    val namePlaceholder: String,
    val moreNamesBtn: String,
    val nameErrEmpty: String,
    val nameErrTooLong: String,
    val nameErrChars: String,
    val namePreviewGreeting: String, // {{name}}
    val permTitle: String,
    val permBody: String,
    val permNote: String,
    val importTitle: String,
    val importSubtitle: String, // {{count}}
    val importBtn: String,
    // Today
    val statusChillin: String,
    val statusZoomin: String,
    val statusGoalDone: String,
    val statusWalking: String,
    val statusResting: String,
    val ofGoalSteps: String, // {{goal}}
    val lifetimeLabel: String,
    val stageLabel: String, // {{num}}
    val permDeniedTitle: String,
    val permDeniedBody: String, // {{name}}
    val hcUpdateTitle: String,
    val hcUpdateBody: String,
    val hcUnavailableNote: String,
    val shareMomentCta: String,
    // Evolution
    val evoTitle: String,
    val evoRemaining: String, // {{remaining}}, {{nextStage}}
    val evoMaxReached: String, // {{name}}
    val evoAllStages: String,
    val evoStepsReq: String, // {{steps}}
    val evoUnlocked: String,
    val evoLocked: String,
    // Journey
    val journeyTitle: String,
    val statThisWeek: String,
    val statBestDay: String,
    val statLifetime: String,
    val statGoalDays: String,
    val journeyLast7: String,
    val journeyHistory: String,
    val quietDayLabel: String,
    val goalHitLabel: String,
    val stepsUnit: String,
    // Achievements
    val achTitle: String,
    val achSubtitle: String, // {{count}}, {{total}}
    val achTapToShare: String,
    // Stage Unlock
    val unlockBanner: String,
    val unlockTitle: String, // {{name}}, {{stage}}
    val unlockSubtitle: String,
    // Share Card
    val shareModalTitle: String,
    val shareHeadline: String, // {{name}}, {{steps}}
    val shareGenerating: String,
    // Settings
    val settingsTitle: String,
    val settingLanguage: String,
    val settingDailyGoal: String,
    val settingCustomGoal: String,
    val settingPetName: String,
    val settingNotifications: String,
    val settingNotifTime: String,
    val settingTone: String,
    val settingRerunQuiz: String,
    val settingPrivacy: String,
    val settingAbout: String,
    val settingVersion: String,
    val disclaimerTitle: String,
    val disclaimerBody: String,
    val privacyRationaleTitle: String,
    val privacyRationaleBody: String,
    val notifPromptTitle: String,
    val notifPromptBody: String, // {{name}}
    val notifAllowBtn: String,
    val savedFeedback: String,
    val settingHealthConnect: String,
    val hcUnavailableShort: String,
    // Accessories
    val evoAccessoriesTitle: String,
    val evoAccessoriesHint: String,
    // Preview Mode
    val previewModeBanner: String,
    val previewExitBtn: String,
    val settingPreviewMode: String,
    val settingPreviewDesc: String,
    val previewPoseLabel: String,
    val previewStageLabel: String,
    // Journey Heatmap
    val journeyCalendarTitle: String,
    val journeyStrollLabel: String,
    val journeyShareDayBtn: String,
    val journeyLegendQuiet: String,
    val journeyLegendGoal: String,
    // Custom Time Picker & Test Notification
    val settingPickTimeBtn: String,
    val settingTestNotifBtn: String,
    val testNotifSentFeedback: String,
    val cancelBtn: String,
    // Full-screen Welcome Hero
    val welcomeGreetingBadge: String,
    val welcomeHeadline: String,
    val welcomeSubtitle: String,
    val welcomeCta: String,
    val tapToPetHint: String,
    val langSwitchShort: String,
    // Sound & Haptics
    val settingSoundAndHaptics: String,
    val settingSoundToggle: String,
    val settingHapticsToggle: String,
    val settingTestChimeBtn: String,
    val chimePlayedFeedback: String,
    // Flagship Quiz Copy
    val quizStepOf: String, // {{step}}, {{total}}
    val quizFooterHint: String,
    val quizRecommended: String,
    val quizQ1Eyebrow: String,
    val quizQ1Subtitle: String,
    val quizQ2Eyebrow: String,
    val quizQ2Subtitle: String,
    val quizQ3Eyebrow: String,
    val quizQ3Subtitle: String,
    val quizQ4Eyebrow: String,
    val quizQ4Subtitle: String,
    val quizQ5Eyebrow: String,
    val quizQ5Subtitle: String,
    // Interactive Step Streak Graph
    val chartTitle: String,
    val chartWeekly: String,
    val chartMonthly: String,
    val chartBestRun: String,
    val chartCurrentRun: String,
    val chartTotalLabel: String,
    val chartAvgLabel: String,
    val chartGoalLine: String,
    val chartDayUnit: String,
    val chartDaysUnit: String,
    val chartScrubHint: String,
    val chartEmptyNote: String,
    // UX Polish & Interactive Affordances
    val stepsRemainingToGoal: String, // {{remaining}}
    val goalReachedBadge: String,
    val journeyTodayBtn: String,
    val prevMonthDesc: String,
    val nextMonthDesc: String,
    val evoSpotlightKeepsake: String, // {{item}}
    val evoUnlockedAt: String, // {{steps}}
    val evoMoreToUnlock: String, // {{remaining}}
    val hcStatusConnected: String,
    val hcStatusPermissionOff: String,
    val hcStatusUpdateNeeded: String,
    val hcStatusUnavailable: String,
    val goalClampedFeedback: String, // {{goal}}
    val achLockedSnackbar: String, // {{title}}, {{hint}}
    val refreshStepsDesc: String,
    val milestoneQuarterTitle: String,
    val milestoneHalfTitle: String,
    val milestoneThreeQuarterTitle: String,
    val milestoneGoalTitle: String,
    val milestoneBadgeTitle: String,
    val milestoneSubPraise: String, // {{name}}
    // Live Motion Sync Status
    val statusStill: String,
    val statusWalkingMotion: String,
    val statusRunningMotion: String
)

object CopyDeck {
    private val EN = Strings(
        brand = "STEPPYBARA",
        tagline = "Walk together. Grow together.",
        navToday = "Today",
        navEvolution = "Evolution",
        navJourney = "Journey",
        navAchievements = "Badges",
        continueBtn = "Continue",
        backBtn = "Back",
        skipBtn = "Maybe later",
        doneBtn = "Done",
        saveBtn = "Save",
        shareBtn = "Share",
        closeBtn = "Close",
        allowAccessBtn = "Allow step access",
        installHealthConnectBtn = "Install Health Connect",
        openSettingsBtn = "Open settings",
        langTitle = "Choose your language",
        langSubtitle = "You can switch languages anytime in Settings.",
        meetTitle = "Meet your calm walking buddy",
        meetSubtitle = "Every real step you take helps your capybara grow — no penalties, no pressure, ever.",
        quizQ1 = "What daily step goal feels right?",
        quizQ2 = "When do you usually walk?",
        quizQ3 = "How should your capybara cheer you on?",
        quizQ4 = "Why do you want to walk more?",
        quizQ5 = "What's your capybara's personality?",
        nameTitle = "What's your capybara's name?",
        namePlaceholder = "Type a name (1–16 characters)",
        moreNamesBtn = "More names",
        nameErrEmpty = "Please pick or type a name.",
        nameErrTooLong = "Keep it 16 characters or shorter.",
        nameErrChars = "Use letters, numbers, or spaces only.",
        namePreviewGreeting = "Hi, I'm {{name}}!",
        permTitle = "Connect your steps",
        permBody = "STEPPYBARA reads your step count from Health Connect so your companion grows with you. Your data stays 100% on this device.",
        permNote = "Read-only access to Steps. Never uploaded or shared.",
        importTitle = "Counting your last 30 days…",
        importSubtitle = "We found {{count}} steps to start your journey together!",
        importBtn = "Start walking",
        statusChillin = "Chillin'",
        statusZoomin = "Zoomin'",
        statusGoalDone = "Goal done!",
        statusWalking = "Strollin'",
        statusResting = "Resting",
        ofGoalSteps = "of {{goal}} steps",
        lifetimeLabel = "Lifetime steps",
        stageLabel = "Stage {{num}}",
        permDeniedTitle = "Step access is off",
        permDeniedBody = "{{name}} can't see your steps yet. Want to turn on Health Connect access?",
        hcUpdateTitle = "Health Connect needed",
        hcUpdateBody = "Install or update Health Connect from Google Play to sync your steps automatically.",
        hcUnavailableNote = "Health Connect isn't available on this device. Your companion stays at 0 steps safely.",
        shareMomentCta = "Share today's moment",
        evoTitle = "Evolution",
        evoRemaining = "{{remaining}} steps to {{nextStage}}",
        evoMaxReached = "{{name}} is a true Legend of the Path!",
        evoAllStages = "All 8 stages",
        evoStepsReq = "{{steps}} steps",
        evoUnlocked = "Unlocked",
        evoLocked = "Ahead",
        journeyTitle = "Journey",
        statThisWeek = "This week",
        statBestDay = "Best day",
        statLifetime = "Lifetime",
        statGoalDays = "Goal days",
        journeyLast7 = "Last 7 days",
        journeyHistory = "Daily log",
        quietDayLabel = "Quiet rest day",
        goalHitLabel = "Goal reached",
        stepsUnit = "steps",
        achTitle = "Achievements",
        achSubtitle = "{{count}} of {{total}} permanent milestones",
        achTapToShare = "Tap unlocked badges to share",
        unlockBanner = "NEW STAGE UNLOCKED",
        unlockTitle = "{{name}} became a {{stage}}!",
        unlockSubtitle = "Every gentle step brought you both here. Evolution never goes backwards.",
        shareModalTitle = "Share Moment",
        shareHeadline = "{{name}} and I did {{steps}} steps today.",
        shareGenerating = "Creating card…",
        settingsTitle = "Settings",
        settingLanguage = "Language",
        settingDailyGoal = "Daily step goal",
        settingCustomGoal = "Custom goal (1,000–30,000)",
        settingPetName = "Capybara name",
        settingNotifications = "Daily reminder (max 1/day)",
        settingNotifTime = "Reminder time",
        settingTone = "Cheer style",
        settingRerunQuiz = "Re-run onboarding quiz",
        settingPrivacy = "Privacy & Health Connect",
        settingAbout = "About & Disclaimer",
        settingVersion = "Version 1.0",
        disclaimerTitle = "Wellness Disclaimer",
        disclaimerBody = "STEPPYBARA is a wellness companion, not a medical device. It does not diagnose, treat, cure, or prevent any medical condition. Always consult a healthcare professional for medical advice.",
        privacyRationaleTitle = "How STEPPYBARA uses step data",
        privacyRationaleBody = "STEPPYBARA requests read-only foreground access to Steps from Health Connect (android.permission.health.READ_STEPS) to read your daily and last-30-day step totals and evolve your virtual capybara. Optional POST_NOTIFICATIONS permission is used only if you enable the daily local reminder (max 1/day, skipped when your goal is reached). All step data, profile settings, and badges are stored strictly in a local on-device SQLite database (Room) with Android cloud backup and device transfer disabled. STEPPYBARA has no accounts, no ads, no analytics, no internet permission, and never uploads, sells, or shares your data with third parties. Share cards are created locally only when you tap Share and sent only to the app you choose. You can revoke step access anytime in Health Connect settings and delete all local app data by clearing storage or uninstalling STEPPYBARA.",
        notifPromptTitle = "Gentle daily nudge?",
        notifPromptBody = "{{name}} can send at most one calm reminder a day — skipped whenever you already hit your goal.",
        notifAllowBtn = "Enable reminder",
        savedFeedback = "Saved!",
        settingHealthConnect = "Health Connect",
        hcUnavailableShort = "Health Connect unavailable · showing 0 steps",
        evoAccessoriesTitle = "Companion style",
        evoAccessoriesHint = "Optional keepsakes unlocked by stage",
        previewModeBanner = "PREVIEW MODE · sample view only",
        previewExitBtn = "Exit",
        settingPreviewMode = "Preview Mode",
        settingPreviewDesc = "Safely explore poses, scenes & stages without changing real step data.",
        previewPoseLabel = "Activity pose",
        previewStageLabel = "Evolution stage",
        journeyCalendarTitle = "Monthly rhythm",
        journeyStrollLabel = "Lovely stroll",
        journeyShareDayBtn = "Share day",
        journeyLegendQuiet = "Rest",
        journeyLegendGoal = "Goal",
        settingPickTimeBtn = "Custom time",
        settingTestNotifBtn = "Send test reminder",
        testNotifSentFeedback = "Test reminder sent!",
        cancelBtn = "Cancel",
        welcomeGreetingBadge = "Nice to meet you",
        welcomeHeadline = "Welcome to your calm stride",
        welcomeSubtitle = "Every real step helps your capybara grow — no penalties, no pressure, ever.",
        welcomeCta = "Get started",
        tapToPetHint = "Tap to say hi",
        langSwitchShort = "عربي",
        settingSoundAndHaptics = "Sound & Haptics",
        settingSoundToggle = "Gentle chimes",
        settingHapticsToggle = "Haptic feedback",
        settingTestChimeBtn = "Play sample chime",
        chimePlayedFeedback = "Sweet chime!",
        quizStepOf = "{{step}} of {{total}}",
        quizFooterHint = "You can adjust this anytime in Settings",
        quizRecommended = "Recommended",
        quizQ1Eyebrow = "DAILY RHYTHM",
        quizQ1Subtitle = "Pick a comfortable pace. You can change it whenever life shifts.",
        quizQ2Eyebrow = "WALKING WINDOW",
        quizQ2Subtitle = "We'll time your optional gentle nudge around when you love to stroll.",
        quizQ3Eyebrow = "VOICE & TONE",
        quizQ3Subtitle = "Choose how your capybara cheers you on — always zero guilt.",
        quizQ4Eyebrow = "YOUR WHY",
        quizQ4Subtitle = "This shapes the warm little notes you'll see along the path.",
        quizQ5Eyebrow = "COMPANION VIBE",
        quizQ5Subtitle = "Pick the energy that matches your buddy — it sets their idle pose and name ideas.",
        chartTitle = "Step streak graph",
        chartWeekly = "Weekly",
        chartMonthly = "Monthly",
        chartBestRun = "Best run",
        chartCurrentRun = "Active",
        chartTotalLabel = "Total",
        chartAvgLabel = "Avg / day",
        chartGoalLine = "Goal",
        chartDayUnit = "day",
        chartDaysUnit = "days",
        chartScrubHint = "Tap or slide across the graph to explore any day",
        chartEmptyNote = "Walks you take will bloom along this curve",
        stepsRemainingToGoal = "{{remaining}} steps to go",
        goalReachedBadge = "Daily goal reached",
        journeyTodayBtn = "Today",
        prevMonthDesc = "Previous month",
        nextMonthDesc = "Next month",
        evoSpotlightKeepsake = "Keepsake: {{item}}",
        evoUnlockedAt = "Unlocks at {{steps}} steps",
        evoMoreToUnlock = "{{remaining}} steps away",
        hcStatusConnected = "Connected · reading steps",
        hcStatusPermissionOff = "Permission off · tap to open",
        hcStatusUpdateNeeded = "Update or install needed",
        hcStatusUnavailable = "Unavailable on this device",
        goalClampedFeedback = "Goal adjusted to {{goal}} (1,000–30,000)",
        achLockedSnackbar = "{{title}} — {{hint}}",
        refreshStepsDesc = "Refresh steps",
        milestoneQuarterTitle = "25% · Warming up!",
        milestoneHalfTitle = "50% · Halfway there!",
        milestoneThreeQuarterTitle = "75% · Almost at your goal!",
        milestoneGoalTitle = "100% · Daily goal reached!",
        milestoneBadgeTitle = "New badge unlocked!",
        milestoneSubPraise = "{{name}} is cheering with you",
        statusStill = "Standing still",
        statusWalkingMotion = "Walking",
        statusRunningMotion = "Running"
    )

    private val AR = Strings(
        brand = "STEPPYBARA",
        tagline = "امشِ معاً. وانموا معاً.",
        navToday = "اليوم",
        navEvolution = "التطور",
        navJourney = "الرحلة",
        navAchievements = "الإنجازات",
        continueBtn = "متابعة",
        backBtn = "رجوع",
        skipBtn = "لاحقاً",
        doneBtn = "تم",
        saveBtn = "حفظ",
        shareBtn = "مشاركة",
        closeBtn = "إغلاق",
        allowAccessBtn = "السماح بالوصول للخطوات",
        installHealthConnectBtn = "تثبيت Health Connect",
        openSettingsBtn = "فتح الإعدادات",
        langTitle = "اختر لغتك",
        langSubtitle = "يمكنك تغيير اللغة في أي وقت من الإعدادات.",
        meetTitle = "تعرّف على رفيق المشي اللطيف",
        meetSubtitle = "كل خطوة حقيقية تساعد صديقك الكابيبارا على النمو — بدون عقوبات أو ضغط أبداً.",
        quizQ1 = "ما هدفك اليومي المناسب من الخطوات؟",
        quizQ2 = "متى تحب المشي عادةً؟",
        quizQ3 = "كيف تحب أن يشجعك صديقك؟",
        quizQ4 = "لماذا تريد أن تمشي أكثر؟",
        quizQ5 = "ما شخصية صديقك؟",
        nameTitle = "ما اسم صديقك الكابيبارا؟",
        namePlaceholder = "اكتب اسماً (1–16 حرفاً)",
        moreNamesBtn = "أسماء أخرى",
        nameErrEmpty = "اختر أو اكتب اسماً لطيفاً.",
        nameErrTooLong = "اجعل الاسم 16 حرفاً أو أقل.",
        nameErrChars = "استخدم حروفاً أو أرقاماً أو مسافات فقط.",
        namePreviewGreeting = "أهلاً، أنا {{name}}!",
        permTitle = "اربط خطواتك",
        permBody = "يقرأ STEPPYBARA خطواتك من Health Connect لينمو رفيقك معك. تبقى بياناتك كاملة على جهازك فقط.",
        permNote = "صلاحية قراءة الخطوات فقط. لا تُرسل ولا تُشارك أبداً.",
        importTitle = "نحسب آخر 30 يوماً…",
        importSubtitle = "وجدنا {{count}} خطوة لنبدأ رحلتنا معاً!",
        importBtn = "لنبدأ المشي",
        statusChillin = "يرتاح",
        statusZoomin = "ينطلق!",
        statusGoalDone = "تم الهدف!",
        statusWalking = "يتمشى",
        statusResting = "راحة",
        ofGoalSteps = "من {{goal}} خطوة",
        lifetimeLabel = "إجمالي الخطوات",
        stageLabel = "المرحلة {{num}}",
        permDeniedTitle = "الوصول للخطوات متوقف",
        permDeniedBody = "لا يستطيع {{name}} رؤية خطواتك بعد. هل تفعّل الوصول عبر Health Connect؟",
        hcUpdateTitle = "تطبيق Health Connect مطلوب",
        hcUpdateBody = "ثبّت أو حدّث Health Connect من متجر Google Play لمزامنة خطواتك تلقائياً.",
        hcUnavailableNote = "Health Connect غير متوفر على هذا الجهاز. سيبقى رفيقك بأمان عند 0 خطوة.",
        shareMomentCta = "شارك لحظة اليوم",
        evoTitle = "التطور",
        evoRemaining = "{{remaining}} خطوة إلى {{nextStage}}",
        evoMaxReached = "{{name}} أصبح أسطورة الدروب بحق!",
        evoAllStages = "كل المراحل الثماني",
        evoStepsReq = "{{steps}} خطوة",
        evoUnlocked = "مفتوحة",
        evoLocked = "قادمة",
        journeyTitle = "الرحلة",
        statThisWeek = "هذا الأسبوع",
        statBestDay = "أفضل يوم",
        statLifetime = "الإجمالي",
        statGoalDays = "أيام الهدف",
        journeyLast7 = "آخر 7 أيام",
        journeyHistory = "السجل اليومي",
        quietDayLabel = "يوم راحة هادئ",
        goalHitLabel = "تم الهدف",
        stepsUnit = "خطوة",
        achTitle = "الإنجازات",
        achSubtitle = "{{count}} من {{total}} إنجازات دائمة",
        achTapToShare = "اضغط على أي إنجاز مفتوح لمشاركته",
        unlockBanner = "تم فتح مرحلة جديدة",
        unlockTitle = "{{name}} أصبح {{stage}}!",
        unlockSubtitle = "كل خطوة هادئة أوصلتكما إلى هنا. التطور لا يعود للخلف أبداً.",
        shareModalTitle = "بطاقة المشاركة",
        shareHeadline = "أنا و{{name}} مشينا {{steps}} خطوة اليوم.",
        shareGenerating = "جارٍ تجهيز البطاقة…",
        settingsTitle = "الإعدادات",
        settingLanguage = "اللغة",
        settingDailyGoal = "الهدف اليومي",
        settingCustomGoal = "هدف مخصص (1,000–30,000)",
        settingPetName = "اسم الكابيبارا",
        settingNotifications = "تذكير يومي (مرة واحدة كحد أقصى)",
        settingNotifTime = "وقت التذكير",
        settingTone = "أسلوب التشجيع",
        settingRerunQuiz = "إعادة أسئلة البداية",
        settingPrivacy = "الخصوصية و Health Connect",
        settingAbout = "حول التطبيق وإخلاء المسؤولية",
        settingVersion = "الإصدار 1.0",
        disclaimerTitle = "إخلاء مسؤولية العافية",
        disclaimerBody = "تطبيق STEPPYBARA هو رفيق للمشي والعافية وليس جهازاً طبياً، ولا يقوم بتشخيص أو علاج أو منع أي حالة طبية. استشر طبيباً مختصاً دائماً للحصول على المشورة الطبية.",
        privacyRationaleTitle = "كيف يستخدم STEPPYBARA بيانات الخطوات",
        privacyRationaleBody = "يطلب STEPPYBARA صلاحية قراءة الخطوات فقط وفي الواجهة من Health Connect (android.permission.health.READ_STEPS) لحساب مجموع خطواتك اليومية ولآخر 30 يوماً وتطوير صديقك الكابيبارا. وتُستخدم صلاحية الإشعارات الاختيارية (POST_NOTIFICATIONS) فقط إذا فعّلت التذكير اليومي المحلي (مرة واحدة يومياً كحد أقصى، ويُتخطى عند تحقيق هدفك). تُحفظ جميع بيانات الخطوات والإعدادات والإنجازات محلياً داخل قاعدة بيانات SQLite على جهازك فقط (Room) مع إيقاف النسخ الاحتياطي السحابي ونقل البيانات. لا يحتوي STEPPYBARA على حسابات أو إعلانات أو تحليلات أو صلاحية إنترنت، ولا يرفع بياناتك أو يبيعها أو يشاركها مع أي طرف ثالث. يتم إنشاء بطاقات المشاركة محلياً فقط عند الضغط على مشاركة وإرسالها للتطبيق الذي تختاره. يمكنك إلغاء صلاحية الخطوات في أي وقت من إعدادات Health Connect وحذف جميع البيانات المحلية عبر مسح بيانات التطبيق أو إزالته.",
        notifPromptTitle = "تذكير يومي لطيف؟",
        notifPromptBody = "يمكن أن يرسل لك {{name}} تذكيراً هادئاً واحداً على الأكثر يومياً — ويُلغى تلقائياً إذا حققت هدفك.",
        notifAllowBtn = "تفعيل التذكير",
        savedFeedback = "تم الحفظ!",
        settingHealthConnect = "اتصال Health Connect",
        hcUnavailableShort = "Health Connect غير متوفر · نعرض 0 خطوة",
        evoAccessoriesTitle = "إكسسوار الرفيق",
        evoAccessoriesHint = "لمسات اختيارية تُفتح مع كل مرحلة",
        previewModeBanner = "وضع المعاينة · عرض تجريبي فقط",
        previewExitBtn = "خروج",
        settingPreviewMode = "وضع المعاينة",
        settingPreviewDesc = "استكشف الحالات والمشاهد والمراحل بأمان دون تغيير بياناتك الحقيقية.",
        previewPoseLabel = "حالة النشاط",
        previewStageLabel = "مرحلة التطور",
        journeyCalendarTitle = "إيقاع الشهر",
        journeyStrollLabel = "نزهة لطيفة",
        journeyShareDayBtn = "شارك اليوم",
        journeyLegendQuiet = "راحة",
        journeyLegendGoal = "الهدف",
        settingPickTimeBtn = "وقت مخصص",
        settingTestNotifBtn = "إرسال تذكير تجريبي",
        testNotifSentFeedback = "تم إرسال التذكير التجريبي!",
        cancelBtn = "إلغاء",
        welcomeGreetingBadge = "سعداء بلقائك",
        welcomeHeadline = "أهلاً بك في خطوتك الهادئة",
        welcomeSubtitle = "كل خطوة حقيقية تساعد صديقك الكابيبارا على النمو — بدون عقوبات أو ضغط أبداً.",
        welcomeCta = "ابدأ الآن",
        tapToPetHint = "المس للترحيب",
        langSwitchShort = "EN",
        settingSoundAndHaptics = "الصوت والاهتزاز",
        settingSoundToggle = "نغمات لطيفة",
        settingHapticsToggle = "اهتزاز لمسي خفيف",
        settingTestChimeBtn = "تجربة النغمة",
        chimePlayedFeedback = "نغمة لطيفة!",
        quizStepOf = "{{step}} من {{total}}",
        quizFooterHint = "يمكنك تعديل هذا في أي وقت من الإعدادات",
        quizRecommended = "موصى به",
        quizQ1Eyebrow = "إيقاعك اليومي",
        quizQ1Subtitle = "اختر هدفاً مريحاً لك. يمكنك تغييره متى شئت بدون أي ضغط.",
        quizQ2Eyebrow = "وقت المشي",
        quizQ2Subtitle = "سنضبط وقت التذكير اللطيف الاختياري حسب وقتك المفضل.",
        quizQ3Eyebrow = "أسلوب التشجيع",
        quizQ3Subtitle = "اختر كيف يشجعك صديقك الكابيبارا — دائماً بلطف وبدون لوم.",
        quizQ4Eyebrow = "دافعك",
        quizQ4Subtitle = "يساعدنا هذا في اختيار الرسائل الدافئة التي تناسب رحلتك.",
        quizQ5Eyebrow = "شخصية الرفيق",
        quizQ5Subtitle = "اختر الطابع الذي يشبه صديقك لتحديد وضعيته واقتراحات الأسماء.",
        chartTitle = "مخطط سلسلة الخطوات",
        chartWeekly = "أسبوعي",
        chartMonthly = "شهري",
        chartBestRun = "أفضل سلسلة",
        chartCurrentRun = "الحالية",
        chartTotalLabel = "الإجمالي",
        chartAvgLabel = "المتوسط",
        chartGoalLine = "الهدف",
        chartDayUnit = "يوم",
        chartDaysUnit = "أيام",
        chartScrubHint = "المس أو اسحب على المخطط لاستعراض كل يوم",
        chartEmptyNote = "ستزهر خطواتك على هذا المنحنى مع كل نزهة",
        stepsRemainingToGoal = "متبقي {{remaining}} خطوة",
        goalReachedBadge = "تم تحقيق هدف اليوم",
        journeyTodayBtn = "اليوم",
        prevMonthDesc = "الشهر السابق",
        nextMonthDesc = "الشهر التالي",
        evoSpotlightKeepsake = "التذكار: {{item}}",
        evoUnlockedAt = "يُفتح عند {{steps}} خطوة",
        evoMoreToUnlock = "متبقي {{remaining}} خطوة",
        hcStatusConnected = "متصل · يقرأ الخطوات",
        hcStatusPermissionOff = "الصلاحية متوقفة · اضغط للفتح",
        hcStatusUpdateNeeded = "يتطلب التثبيت أو التحديث",
        hcStatusUnavailable = "غير متوفر على هذا الجهاز",
        goalClampedFeedback = "تم ضبط الهدف إلى {{goal}} (1,000–30,000)",
        achLockedSnackbar = "{{title}} — {{hint}}",
        refreshStepsDesc = "تحديث الخطوات",
        milestoneQuarterTitle = "25% · بداية دافئة!",
        milestoneHalfTitle = "50% · قطعت نصف الطريق!",
        milestoneThreeQuarterTitle = "75% · اقتربت من هدفك!",
        milestoneGoalTitle = "100% · تم تحقيق هدف اليوم!",
        milestoneBadgeTitle = "تم فتح إنجاز جديد!",
        milestoneSubPraise = "{{name}} يحتفل معك بفرح",
        statusStill = "واقف بلا حركة",
        statusWalkingMotion = "يمشي",
        statusRunningMotion = "يركض"
    )

    fun strings(lang: AppLanguage): Strings = if (lang == AppLanguage.AR) AR else EN

    fun walkTimeLabel(wt: WalkTime, lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> when (wt) {
            WalkTime.MORNING -> "Morning (08:30)"
            WalkTime.AFTERNOON -> "Afternoon (14:00)"
            WalkTime.EVENING -> "Evening (18:30)"
            WalkTime.ANY -> "Whenever (12:00)"
        }
        AppLanguage.AR -> when (wt) {
            WalkTime.MORNING -> "صباحاً (08:30)"
            WalkTime.AFTERNOON -> "بعد الظهر (14:00)"
            WalkTime.EVENING -> "مساءً (18:30)"
            WalkTime.ANY -> "في أي وقت (12:00)"
        }
    }

    fun toneLabel(tone: CheerTone, lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> when (tone) {
            CheerTone.GENTLE -> "Gentle"
            CheerTone.PLAYFUL -> "Playful"
            CheerTone.ENERGETIC -> "Energetic"
            CheerTone.QUIET -> "Quiet (reminders off)"
        }
        AppLanguage.AR -> when (tone) {
            CheerTone.GENTLE -> "بلطف"
            CheerTone.PLAYFUL -> "بمرح"
            CheerTone.ENERGETIC -> "بحماس"
            CheerTone.QUIET -> "بهدوء (بدون تذكير)"
        }
    }

    fun motiveLabel(motive: WalkMotive, lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> when (motive) {
            WalkMotive.HEALTH -> "Feel healthier"
            WalkMotive.MIND -> "Clear my mind"
            WalkMotive.HABIT -> "Build a habit"
            WalkMotive.FUN -> "Just for fun"
        }
        AppLanguage.AR -> when (motive) {
            WalkMotive.HEALTH -> "صحة أفضل"
            WalkMotive.MIND -> "صفاء ذهن"
            WalkMotive.HABIT -> "بناء عادة"
            WalkMotive.FUN -> "للمتعة"
        }
    }

    fun personalityLabel(p: Personality, lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> when (p) {
            Personality.CALM -> "Calm"
            Personality.PLAYFUL -> "Playful"
            Personality.BRAVE -> "Brave"
            Personality.SLEEPY -> "Sleepy & cozy"
        }
        AppLanguage.AR -> when (p) {
            Personality.CALM -> "هادئ"
            Personality.PLAYFUL -> "مرح"
            Personality.BRAVE -> "شجاع"
            Personality.SLEEPY -> "كسول لطيف"
        }
    }

    fun goalSubtitle(goal: Int, lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> when (goal) {
            4000 -> "Light & breezy · ~30 min walk"
            6000 -> "Balanced & cozy · ~45 min walk"
            8000 -> "Active stride · ~60 min walk"
            else -> "Big joyful day · ~75 min walk"
        }
        AppLanguage.AR -> when (goal) {
            4000 -> "بداية خفيفة · حوالي 30 دقيقة مشي"
            6000 -> "متوازن ولطيف · حوالي 45 دقيقة مشي"
            8000 -> "نشاط رائع · حوالي 60 دقيقة مشي"
            else -> "يوم حافل · حوالي 75 دقيقة مشي"
        }
    }

    fun walkTimeShort(wt: WalkTime, lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> when (wt) {
            WalkTime.MORNING -> "Morning"
            WalkTime.AFTERNOON -> "Afternoon"
            WalkTime.EVENING -> "Evening"
            WalkTime.ANY -> "Whenever"
        }
        AppLanguage.AR -> when (wt) {
            WalkTime.MORNING -> "صباحاً"
            WalkTime.AFTERNOON -> "بعد الظهر"
            WalkTime.EVENING -> "مساءً"
            WalkTime.ANY -> "أي وقت"
        }
    }

    fun walkTimeDesc(wt: WalkTime, lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> when (wt) {
            WalkTime.MORNING -> "08:30 · Fresh start"
            WalkTime.AFTERNOON -> "14:00 · Midday reset"
            WalkTime.EVENING -> "18:30 · Golden hour"
            WalkTime.ANY -> "12:00 · Easy & flexible"
        }
        AppLanguage.AR -> when (wt) {
            WalkTime.MORNING -> "08:30 · بداية منعشة"
            WalkTime.AFTERNOON -> "14:00 · استراحة منتصف اليوم"
            WalkTime.EVENING -> "18:30 · وقت الغروب"
            WalkTime.ANY -> "12:00 · مرن ومريح"
        }
    }

    fun toneSample(tone: CheerTone, lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> when (tone) {
            CheerTone.GENTLE -> "“No rush today — enjoying the calm.”"
            CheerTone.PLAYFUL -> "“Balancing a dream yuzu. Care for a walk?”"
            CheerTone.ENERGETIC -> "“Fresh day ahead — cheering your first step!”"
            CheerTone.QUIET -> "“Silent companion mode. No nudges sent.”"
        }
        AppLanguage.AR -> when (tone) {
            CheerTone.GENTLE -> "«بدون استعجال — نستمتع بالهدوء معك.»"
            CheerTone.PLAYFUL -> "«مستعد لنزهة لطيفة اليوم؟»"
            CheerTone.ENERGETIC -> "«يوم رائع جديد — نشجعك لأول خطوة!»"
            CheerTone.QUIET -> "«وضع هادئ تماماً بدون أي إشعارات.»"
        }
    }

    fun motiveDesc(motive: WalkMotive, lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> when (motive) {
            WalkMotive.HEALTH -> "Steady energy & light daily movement"
            WalkMotive.MIND -> "Fresh air, calm thoughts & less stress"
            WalkMotive.HABIT -> "Tiny repeatable steps that stick gently"
            WalkMotive.FUN -> "Watch your capybara evolve & celebrate"
        }
        AppLanguage.AR -> when (motive) {
            WalkMotive.HEALTH -> "طاقة متجددة وحركة يومية خفيفة"
            WalkMotive.MIND -> "هواء نقي وصفاء ذهن وهدوء أكثر"
            WalkMotive.HABIT -> "خطوات بسيطة ومستمرة بدون ضغط"
            WalkMotive.FUN -> "شاهد صديقك الكابيبارا ينمو ويحتفل"
        }
    }

    fun personalityTrait(p: Personality, lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> when (p) {
            Personality.CALM -> "Zen & steady"
            Personality.PLAYFUL -> "Silly & bright"
            Personality.BRAVE -> "Bold explorer"
            Personality.SLEEPY -> "Soft & snug"
        }
        AppLanguage.AR -> when (p) {
            Personality.CALM -> "هادئ ومتزن"
            Personality.PLAYFUL -> "مرح ومشرق"
            Personality.BRAVE -> "مغامر شجاع"
            Personality.SLEEPY -> "دافئ ومسترخٍ"
        }
    }

    /** At least 3 warm non-guilt lines per mood & language, interpolated with {{name}}. */
    fun speechLine(
        lang: AppLanguage,
        mood: MoodState,
        tone: CheerTone,
        petName: String,
        variantIndex: Int
    ): String {
        val pool = when (lang) {
            AppLanguage.EN -> englishLines(mood, tone)
            AppLanguage.AR -> arabicLines(mood, tone)
        }
        val idx = ((variantIndex % pool.size) + pool.size) % pool.size
        return pool[idx].replace("{{name}}", petName)
    }

    private fun englishLines(mood: MoodState, tone: CheerTone): List<String> = when (mood) {
        MoodState.WELCOME -> listOf(
            "Hi, I'm {{name}}! Ready for a walk together?",
            "{{name}} is happy to meet you. One cozy step at a time.",
            "Every stroll helps {{name}} grow!"
        )
        MoodState.ZERO_STEPS -> when (tone) {
            CheerTone.ENERGETIC -> listOf(
                "{{name}} is stretching and ready whenever you are!",
                "Fresh day ahead — {{name}} is cheering for your first stroll.",
                "Even a tiny loop around the room counts with {{name}}."
            )
            CheerTone.PLAYFUL -> listOf(
                "{{name}} is balancing a dream tangerine. Care for a walk?",
                "Cozy start! {{name}} will happily waddle along whenever.",
                "{{name}} is chilling. A short stroll would be lovely."
            )
            else -> listOf(
                "{{name}} is chilling. A short stroll would be lovely.",
                "No rush today — {{name}} is enjoying the quiet cream skies.",
                "Whenever you feel like stepping out, {{name}} is right here."
            )
        }
        MoodState.ACTIVE_RUN -> listOf(
            "Look at you go! {{name}} is zoomin' right beside you!",
            "Nice energy! {{name}} can barely keep those paws still.",
            "Waddle turbo mode! Keep enjoying the stride with {{name}}."
        )
        MoodState.WALKING -> listOf(
            "Nice pace! {{name}} is right behind you.",
            "Step by step, {{name}} is smiling bigger.",
            "What a calm rhythm — {{name}} loves walking with you."
        )
        MoodState.HALF_GOAL -> listOf(
            "Halfway there. {{name}} is smiling.",
            "Over the midpoint! {{name}} brought a celebratory leaf.",
            "You're cruising gently — {{name}} is proud of today's stroll."
        )
        MoodState.GOAL_REACHED -> listOf(
            "Goal done! {{name}} is so proud.",
            "Woohoo! {{name}} is flexing for you today!",
            "Every step added up! Time to rest happy with {{name}}."
        )
        MoodState.RETURNING -> listOf(
            "Welcome back! {{name}} missed the walks — no rush.",
            "So good to see you again! {{name}} saved your favorite spot.",
            "Fresh footsteps whenever you're ready. {{name}} is glad you're here."
        )
        MoodState.NIGHT_REST -> listOf(
            "Cozy evening steps. {{name}} is winding down under a leaf.",
            "Soft night breeze — rest well with {{name}}.",
            "Lovely effort today. {{name}} is getting sleepy and proud."
        )
    }

    private fun arabicLines(mood: MoodState, tone: CheerTone): List<String> = when (mood) {
        MoodState.WELCOME -> listOf(
            "أهلاً، أنا {{name}}! جاهز نمشي معاً؟",
            "{{name}} سعيد جداً بلقائك. خطوة لطيفة في كل مرة.",
            "كل نزهة تساعد {{name}} على النمو!"
        )
        MoodState.ZERO_STEPS -> when (tone) {
            CheerTone.ENERGETIC -> listOf(
                "{{name}} جاهز ونشيط متى بدأت!",
                "يوم جديد رائع — {{name}} يشجعك لأول خطوة.",
                "حتى مشوار قصير جداً يسعد {{name}}."
            )
            CheerTone.PLAYFUL -> listOf(
                "{{name}} يستمتع بالاسترخاء. ما رأيك بنزهة خفيفة؟",
                "بداية هادئة! {{name}} يمشي بجانبك متى شئت.",
                "{{name}} يرتاح الآن. مشوار قصير سيكون رائعاً."
            )
            else -> listOf(
                "{{name}} يرتاح الآن. مشوار قصير سيكون رائعاً.",
                "بدون استعجال — {{name}} يستمتع بالهدوء معك.",
                "متى أحببت أن تتمشى، {{name}} ينتظرك بلطف."
            )
        }
        MoodState.ACTIVE_RUN -> listOf(
            "سرعة رائعة! {{name}} ينطلق بجانبك بكل حماس!",
            "طاقة جميلة! {{name}} يركض معك بسعادة.",
            "إيقاع رائع جداً! استمتع بالمشوار مع {{name}}."
        )
        MoodState.WALKING -> listOf(
            "خطوات رائعة! {{name}} معك خطوة بخطوة.",
            "بكل هدوء وجمال، {{name}} يبتسم لك.",
            "مشي مريح ولطيف — {{name}} يحب صحبتك."
        )
        MoodState.HALF_GOAL -> listOf(
            "وصلنا للنصف. {{name}} مبتسم.",
            "تجاوزنا المنتصف! {{name}} فخور بهذه الخطوات.",
            "تقدم رائع وهادئ — {{name}} سعيد جداً معك."
        )
        MoodState.GOAL_REACHED -> listOf(
            "تم الهدف! {{name}} فخور بك.",
            "إنجاز جميل! {{name}} يحتفل معك اليوم!",
            "كل خطوة صنعت فرقاً! وقت الراحة السعيدة مع {{name}}."
        )
        MoodState.RETURNING -> listOf(
            "أهلاً بعودتك! {{name}} اشتاق لمشاويركم — بدون استعجال.",
            "سعيد برؤيتك مجدداً! {{name}} حفظ مكانك المفضل.",
            "خطوات جديدة متى أردت. {{name}} يفرح بوجودك."
        )
        MoodState.NIGHT_REST -> listOf(
            "مساء هادئ وجميل. {{name}} يستريح تحت ورقته الخضراء.",
            "نسيم الليل لطيف — راحة سعيدة مع {{name}}.",
            "مجهود رائع اليوم. {{name}} يشعر بالرضا والنعاس اللطيف."
        )
    }

    fun format(template: String, replacements: Map<String, String>): String {
        var out = template
        for ((k, v) in replacements) {
            out = out.replace("{{$k}}", v)
        }
        return out
    }

    fun formatGoal(goal: Int, lang: AppLanguage): String =
        format(strings(lang).ofGoalSteps, mapOf("goal" to StepEngine.formatNumber(goal)))
}
