package org.exodus.connect.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging

/**
 * The three notification toggles. Stored on the phone, and mirrored to
 * Firebase topics so the server only sends what each person asked for.
 *  - New Events      -> topic "new_events"
 *  - Instant Alerts  -> topic "live_alerts"
 *  - Event Reminders -> checked on the phone when a reminder fires
 */
class PrefsStore(private val context: Context) {
    private val sp = context.getSharedPreferences("notification_prefs", Context.MODE_PRIVATE)

    var newEvents by mutableStateOf(sp.getBoolean(KEY_NEW, true)); private set
    var reminders by mutableStateOf(sp.getBoolean(KEY_REM, true)); private set
    var instantAlerts by mutableStateOf(sp.getBoolean(KEY_ALERT, true)); private set

    fun updateNewEvents(on: Boolean) {
        newEvents = on; sp.edit().putBoolean(KEY_NEW, on).apply(); syncTopics()
    }

    fun updateReminders(on: Boolean) {
        reminders = on; sp.edit().putBoolean(KEY_REM, on).apply()
    }

    fun updateInstantAlerts(on: Boolean) {
        instantAlerts = on; sp.edit().putBoolean(KEY_ALERT, on).apply(); syncTopics()
    }

    /** Subscribe or unsubscribe this phone from the server topics to match the toggles. */
    fun syncTopics() {
        if (FirebaseApp.getApps(context).isEmpty()) return
        val fm = FirebaseMessaging.getInstance()
        if (newEvents) fm.subscribeToTopic(TOPIC_NEW) else fm.unsubscribeFromTopic(TOPIC_NEW)
        if (instantAlerts) fm.subscribeToTopic(TOPIC_LIVE) else fm.unsubscribeFromTopic(TOPIC_LIVE)
    }

    companion object {
        const val TOPIC_NEW = "new_events"
        const val TOPIC_LIVE = "live_alerts"
        private const val KEY_NEW = "new_events"
        private const val KEY_REM = "reminders"
        private const val KEY_ALERT = "instant_alerts"

        /** Read the reminders toggle without a PrefsStore (used by the alarm receiver). */
        fun remindersEnabled(context: Context): Boolean =
            context.getSharedPreferences("notification_prefs", Context.MODE_PRIVATE)
                .getBoolean(KEY_REM, true)
    }
}
