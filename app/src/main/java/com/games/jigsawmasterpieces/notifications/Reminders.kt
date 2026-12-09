package com.games.jigsawmasterpieces.notifications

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
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.games.jigsawmasterpieces.JigsawApp
import com.games.jigsawmasterpieces.MainActivity
import com.games.jigsawmasterpieces.R
import com.games.jigsawmasterpieces.core.MuseumRules
import com.games.jigsawmasterpieces.core.ReminderMessage
import com.games.jigsawmasterpieces.core.ReminderSchedule
import com.games.jigsawmasterpieces.data.Catalog
import com.games.jigsawmasterpieces.data.Progress
import com.games.jigsawmasterpieces.data.Today
import com.games.jigsawmasterpieces.data.dailyFor
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

/**
 * Avisos de retorno, todos locais (WorkManager). Abrir o jogo cancela e zera o ciclo;
 * sair do jogo agenda o próximo aviso pela [ReminderSchedule] do :core:game.
 */
class ReminderScheduler(private val context: Context, private val progress: Progress) {

    fun onAppForeground(nowMs: Long = System.currentTimeMillis()) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        progress.lastOpenMs = nowMs
        progress.remindersSentSinceOpen = 0
    }

    fun onAppBackground() {
        schedule(anchorMs = progress.lastOpenMs, sentSinceOpen = 0)
    }

    fun schedule(anchorMs: Long, sentSinceOpen: Int, nowMs: Long = System.currentTimeMillis()) {
        val wm = WorkManager.getInstance(context)
        if (!progress.notificationsEnabled || !canNotify(context)) {
            wm.cancelUniqueWork(WORK_NAME)
            return
        }
        val offset = TimeZone.getDefault().getOffset(nowMs).toLong()
        val fireAt = ReminderSchedule.nextFireAt(anchorMs, sentSinceOpen, offset)
        if (fireAt == null) {
            wm.cancelUniqueWork(WORK_NAME)
            return
        }
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay((fireAt - nowMs).coerceAtLeast(0L), TimeUnit.MILLISECONDS)
            .build()
        wm.enqueueUniqueWork(WORK_NAME, ExistingWorkPolicy.REPLACE, request)
    }

    companion object {
        const val WORK_NAME = "return_reminder"
        const val CHANNEL_ID = "reminders"
        const val NOTIFICATION_ID = 1001

        fun canNotify(context: Context): Boolean {
            if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
            return Build.VERSION.SDK_INT < 33 ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        }

        fun createChannel(context: Context) {
            if (Build.VERSION.SDK_INT < 26) return
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply { description = context.getString(R.string.notif_channel_description) }
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }
}

class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val container = (applicationContext as JigsawApp).container
        val progress = container.progress
        if (!progress.notificationsEnabled || !ReminderScheduler.canNotify(applicationContext)) return Result.success()

        val catalog = container.catalog.load()
        val text = messageText(chooseMessage(catalog, progress), catalog)
        post(text)

        val now = System.currentTimeMillis()
        progress.lastReminderMs = now
        progress.remindersSentSinceOpen += 1
        container.reminders.schedule(anchorMs = now, sentSinceOpen = progress.remindersSentSinceOpen, nowMs = now)
        return Result.success()
    }

    private fun chooseMessage(catalog: Catalog, progress: Progress): ReminderMessage {
        val today = Today.now()
        val daily = catalog.dailyFor(today)
        val rooms = MuseumRules.rooms(catalog.museum) { progress.completedLevels(it) }
        val unfinished = progress.lastUnfinished?.takeIf { catalog.artwork(it.artworkId) != null }
        return ReminderMessage.choose(
            unfinished = unfinished,
            dailyArtworkId = daily?.artworkId,
            dailyDoneToday = progress.streak.completedToday(today.epochDay),
            rooms = rooms,
            streakShown = progress.streak.shown(today.epochDay),
        )
    }

    private fun messageText(message: ReminderMessage, catalog: Catalog): String {
        val pt = Locale.getDefault().language == "pt"
        val ctx = applicationContext
        return when (message) {
            is ReminderMessage.Unfinished -> ctx.getString(
                R.string.notif_unfinished,
                message.percent,
                catalog.artwork(message.artworkId)?.title?.get(pt).orEmpty(),
                message.piecesLeft,
            )
            is ReminderMessage.Daily -> ctx.getString(
                R.string.notif_daily,
                catalog.artwork(message.artworkId)?.title?.get(pt).orEmpty(),
            )
            is ReminderMessage.RoomAlmostDone -> ctx.resources.getQuantityString(
                R.plurals.notif_room,
                message.missing,
                message.missing,
                catalog.collection(message.collectionId)?.name?.get(pt).orEmpty(),
            )
            is ReminderMessage.KeepStreak -> ctx.resources.getQuantityString(R.plurals.notif_streak, message.days, message.days)
            ReminderMessage.Generic -> ctx.getString(R.string.notif_generic)
        }
    }

    private fun post(text: String) {
        val ctx = applicationContext
        val intent = Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pending = PendingIntent.getActivity(ctx, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val notification = NotificationCompat.Builder(ctx, ReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(ctx.getString(R.string.app_name))
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        try {
            NotificationManagerCompat.from(ctx).notify(ReminderScheduler.NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // permissão revogada entre a checagem e o aviso: ignora
        }
    }
}
