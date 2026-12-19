package org.exodus.connect.notify

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import org.exodus.connect.data.Event
import org.exodus.connect.data.PrefsStore

object ReminderScheduler {
    /**
     * Schedules a local reminder [minutesBefore] the event starts.
     * Returns false if that moment has already passed.
     */
    fun schedule(context: Context, event: Event, minutesBefore: Int): Boolean {
        val triggerAt = event.startMillis - minutesBefore * 60_000L
        if (triggerAt <= System.currentTimeMillis()) return false
        val am = context.getSystemService(AlarmManager::class.java)
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending(context, event, minutesBefore))
        return true
    }

    private fun pending(context: Context, event: Event, minutesBefore: Int): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java)
            .putExtra("id", event.id.hashCode())
            .putExtra("title", event.title)
            .putExtra("body", "${event.whenText()} • ${event.location}")
            .putExtra("mins", minutesBefore)
        return PendingIntent.getBroadcast(
            context, event.id.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // Respect the "Event Reminders" toggle at the moment the reminder fires.
        if (!PrefsStore.remindersEnabled(context)) return
        val title = intent.getStringExtra("title") ?: return
        val body = intent.getStringExtra("body") ?: ""
        Notifications.show(
            context, intent.getIntExtra("id", 0), "Reminder: $title", body, Notifications.CH_REMINDER
        )
    }
}
