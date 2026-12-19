package org.exodus.connect.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.CalendarContract
import android.widget.Toast
import org.exodus.connect.data.Event

object Intents {
    /** Opens the phone's calendar app with the event pre-filled, ready to save. */
    fun addToCalendar(context: Context, e: Event) {
        val end = e.startMillis + e.durationMinutes * 60_000L
        val intent = Intent(Intent.ACTION_INSERT)
            .setData(CalendarContract.Events.CONTENT_URI)
            .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, e.startMillis)
            .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, end)
            .putExtra(CalendarContract.Events.TITLE, e.title)
            .putExtra(CalendarContract.Events.EVENT_LOCATION, listOf(e.location, e.address).filter { it.isNotBlank() }.joinToString(", "))
            .putExtra(CalendarContract.Events.DESCRIPTION, e.description)
        start(context, intent, "No calendar app found")
    }

    /** Opens Google Maps (or any maps app) with directions to the venue. */
    fun directions(context: Context, e: Event) {
        val place = e.address.ifBlank { e.location }
        val uri = Uri.parse("geo:0,0?q=" + Uri.encode(place))
        start(context, Intent(Intent.ACTION_VIEW, uri), "No maps app found")
    }

    /** Opens this app's system notification settings. */
    fun notificationSettings(context: Context) {
        val intent = Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
        start(context, intent, "Could not open settings")
    }

    private fun start(context: Context, intent: Intent, missing: String) {
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, missing, Toast.LENGTH_LONG).show()
        }
    }
}
