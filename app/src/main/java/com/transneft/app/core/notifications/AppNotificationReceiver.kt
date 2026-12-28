package com.transneft.app.core.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.transneft.app.R

class AppNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(EXTRA_TITLE).orEmpty().ifBlank { "Профсоюз" }
        val body = intent.getStringExtra(EXTRA_BODY).orEmpty().ifBlank { "Есть новое уведомление" }
        val notificationId = intent.getIntExtra(EXTRA_ID, title.hashCode())

        AppNotificationChannels.ensure(context)
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        saveNotificationHistory(context, notificationId, title, body)

        val notification = NotificationCompat.Builder(context, AppNotificationChannels.MAIN_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    companion object {
        const val EXTRA_ID = "extra_id"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_BODY = "extra_body"
    }
}

private fun saveNotificationHistory(context: Context, notificationId: Int, title: String, body: String) {
    val prefs = context.getSharedPreferences("app_notification_history", Context.MODE_PRIVATE)
    val timestamp = System.currentTimeMillis()
    val key = "${timestamp}_$notificationId"
    val previous = runCatching { prefs.getStringSet("history_ids", emptySet()).orEmpty() }.getOrDefault(emptySet())
    val next = (previous + key)
        .sortedByDescending { it.substringBefore('_').toLongOrNull() ?: 0L }
        .take(50)
        .toSet()
    prefs.edit()
        .putStringSet("history_ids", next)
        .putString("title_$key", title)
        .putString("body_$key", body)
        .putLong("time_$key", timestamp)
        .apply()
}

object AppNotificationChannels {
    const val MAIN_CHANNEL_ID = "transneft_main"

    fun ensure(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            MAIN_CHANNEL_ID,
            "Уведомления приложения",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Напоминания о мероприятиях и ответы на обращения"
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }
}
