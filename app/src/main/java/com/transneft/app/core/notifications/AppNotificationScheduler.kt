package com.transneft.app.core.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.transneft.app.feature.home.domain.model.AppealItem
import com.transneft.app.feature.home.domain.model.HomeEvent
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppNotificationScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)
    private val prefs = context.getSharedPreferences("app_notification_state", Context.MODE_PRIVATE)

    fun scheduleEventReminders(events: List<HomeEvent>) {
        val now = System.currentTimeMillis()
        events.forEach { event ->
            val triggerAt = event.date.toEpochMillisOrNull()?.minus(REMINDER_BEFORE_EVENT_MILLIS) ?: return@forEach
            if (triggerAt <= now) return@forEach
            val intent = notificationIntent(
                id = eventReminderNotificationId(event.id),
                title = "Мероприятие завтра",
                body = event.title
            )
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                PendingIntent.getBroadcast(
                    context,
                    eventReminderRequestCode(event.id),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
        }
    }

    fun notifyNewAppealResponses(appeals: List<AppealItem>) {
        val answered = appeals.filter { !it.response.isNullOrBlank() }
        if (!prefs.getBoolean(KEY_APPEAL_RESPONSES_INITIALIZED, false)) {
            prefs.edit()
                .putBoolean(KEY_APPEAL_RESPONSES_INITIALIZED, true)
                .apply {
                    answered.forEach { putString(appealResponseKey(it), it.responseDate.orEmpty()) }
                }
                .apply()
            return
        }

        answered.forEach { appeal ->
            val key = appealResponseKey(appeal)
            val responseStamp = appeal.responseDate.orEmpty().ifBlank { appeal.response.orEmpty() }
            if (prefs.getString(key, null) == responseStamp) return@forEach
            context.sendBroadcast(
                notificationIntent(
                    id = appealResponseNotificationId(appeal.id),
                    title = "Ответ на обращение",
                    body = appeal.subject
                )
            )
            prefs.edit().putString(key, responseStamp).apply()
        }
    }

    private fun notificationIntent(id: Int, title: String, body: String): Intent =
        Intent(context, AppNotificationReceiver::class.java)
            .putExtra(AppNotificationReceiver.EXTRA_ID, id)
            .putExtra(AppNotificationReceiver.EXTRA_TITLE, title)
            .putExtra(AppNotificationReceiver.EXTRA_BODY, body)

    private fun eventReminderRequestCode(eventId: Long): Int = (10_000 + eventId).toInt()
    private fun eventReminderNotificationId(eventId: Long): Int = (20_000 + eventId).toInt()
    private fun appealResponseNotificationId(appealId: Long): Int = (30_000 + appealId).toInt()
    private fun appealResponseKey(appeal: AppealItem): String = "appeal_response_${appeal.id}"

    private fun String.toEpochMillisOrNull(): Long? {
        val parsed = EVENT_FORMATTERS.firstNotNullOfOrNull { formatter ->
            try {
                LocalDateTime.parse(this, formatter)
            } catch (_: DateTimeParseException) {
                null
            }
        } ?: return null
        return parsed.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    companion object {
        private const val KEY_APPEAL_RESPONSES_INITIALIZED = "appeal_responses_initialized"
        private const val REMINDER_BEFORE_EVENT_MILLIS = 24L * 60L * 60L * 1000L
        private val EVENT_FORMATTERS = listOf(
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ISO_LOCAL_DATE_TIME,
        )
    }
}
