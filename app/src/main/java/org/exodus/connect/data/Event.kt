package org.exodus.connect.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** One community event. Field names match the Firestore "events" documents. */
data class Event(
    val id: String = "",
    val title: String = "",
    val startMillis: Long = 0L,
    val durationMinutes: Int = 120,
    val location: String = "",
    val address: String = "",
    val category: String = "Social & Connection",
    /** "upcoming", "live" or "ended". Staff change this from the Staff screen. */
    val status: String = "upcoming",
    val photoUrl: String = "",
    val description: String = ""
) {
    val isLive: Boolean get() = status == STATUS_LIVE

    fun whenText(): String =
        SimpleDateFormat("EEEE, MMM d • h:mm a", Locale.getDefault()).format(Date(startMillis))

    companion object {
        const val STATUS_UPCOMING = "upcoming"
        const val STATUS_LIVE = "live"
        const val STATUS_ENDED = "ended"
        val CATEGORIES = listOf("Social & Connection", "Community & Worship", "Social & Food", "Wellbeing", "Other")
    }
}
