package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.R
import com.example.core.AppLanguage
import com.example.core.CheerTone
import com.example.core.NotificationPrefs
import com.example.core.StepEngine
import com.example.data.SteppyDatabase
import com.example.data.SteppyRepository
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

class DailyReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val repo = SteppyRepository(SteppyDatabase.getInstance(applicationContext).steppyDao())
        val profile = repo.getProfile() ?: return Result.success()
        val prefs = repo.getNotificationPrefs()

        // Never notify if onboarding incomplete, disabled, or tone is quiet
        if (!profile.onboardingDone || !prefs.enabled || profile.tone == CheerTone.QUIET) {
            return Result.success()
        }

        // Skip reminder if today's goal is already reached
        val todayKey = StepEngine.todayKey()
        val todaySteps = repo.getAllDailySteps().firstOrNull { it.dateKey == todayKey }?.steps ?: 0
        if (todaySteps >= profile.goal) {
            return Result.success()
        }

        // Check Android 13+ notification permission gracefully
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return Result.success()
        }

        ReminderScheduler.ensureChannel(applicationContext, profile.language)

        val title = "STEPPYBARA"
        val body = ReminderScheduler.reminderBody(
            petName = profile.petName,
            tone = profile.tone,
            language = profile.language,
            isTest = false
        )

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, ReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_paw)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(applicationContext).notify(ReminderScheduler.NOTIF_ID, notification)
        }
        return Result.success()
    }
}

object ReminderScheduler {
    const val CHANNEL_ID = "steppybara_daily_stroll"
    const val NOTIF_ID = 4201
    private const val WORK_NAME = "steppybara_daily_reminder"

    fun ensureChannel(context: Context, language: AppLanguage = AppLanguage.EN) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val name = if (language == AppLanguage.AR) "تذكير المشي اليومي" else "Daily Stroll Reminder"
        val desc = if (language == AppLanguage.AR) {
            "تذكير هادئ واحد يومياً كحد أقصى من صديقك الكابيبارا."
        } else {
            "Max one gentle daily walking reminder from your capybara."
        }
        val channel = NotificationChannel(
            CHANNEL_ID,
            name,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = desc
        }
        manager.createNotificationChannel(channel)
    }

    fun schedule(
        context: Context,
        prefs: NotificationPrefs,
        tone: CheerTone,
        language: AppLanguage = AppLanguage.EN
    ) {
        val wm = WorkManager.getInstance(context)
        if (!prefs.enabled || tone == CheerTone.QUIET) {
            wm.cancelUniqueWork(WORK_NAME)
            return
        }
        ensureChannel(context, language)
        val now = LocalDateTime.now()
        var target = now.withHour(prefs.hour.coerceIn(0, 23))
            .withMinute(prefs.minute.coerceIn(0, 59))
            .withSecond(0)
            .withNano(0)
        if (!target.isAfter(now)) {
            target = target.plusDays(1)
        }
        val initialDelayMinutes = Duration.between(now, target).toMinutes().coerceAtLeast(1L)

        val request = PeriodicWorkRequestBuilder<DailyReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelayMinutes, TimeUnit.MINUTES)
            .build()

        wm.enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun reminderBody(
        petName: String,
        tone: CheerTone,
        language: AppLanguage,
        isTest: Boolean = false
    ): String {
        val base = when (language) {
            AppLanguage.AR -> when (tone) {
                CheerTone.GENTLE -> "$petName جاهز لنزهة هادئة متى أردت."
                CheerTone.PLAYFUL -> "$petName يحرّك أذنه بلطف — هل نخرج في نزهة مريحة؟"
                CheerTone.ENERGETIC -> "$petName متحمس وجاهز لنمشي معاً بخطوات جميلة!"
                CheerTone.QUIET -> "$petName جاهز لنزهة لطيفة متى أردت."
            }
            AppLanguage.EN -> when (tone) {
                CheerTone.GENTLE -> "$petName is ready for a calm little stroll whenever you are."
                CheerTone.PLAYFUL -> "$petName wiggles an ear — up for a cozy stroll together?"
                CheerTone.ENERGETIC -> "$petName is hyped and ready to stretch those paws with you!"
                CheerTone.QUIET -> "$petName is ready for a stroll whenever you are."
            }
        }
        return if (!isTest) base
        else if (language == AppLanguage.AR) "$base (تذكير تجريبي)"
        else "$base (Test reminder)"
    }

    fun sendTestNotification(
        context: Context,
        petName: String,
        language: AppLanguage,
        tone: CheerTone = CheerTone.GENTLE
    ): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }
        ensureChannel(context, language)
        val body = reminderBody(petName = petName, tone = tone, language = language, isTest = true)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            1002,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_paw)
            .setContentTitle("STEPPYBARA")
            .setContentText(body)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .build()
        return runCatching {
            NotificationManagerCompat.from(context).notify(NOTIF_ID + 1, notification)
            true
        }.getOrDefault(false)
    }
}
