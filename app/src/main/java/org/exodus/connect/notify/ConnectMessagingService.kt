package org.exodus.connect.notify

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import org.exodus.connect.data.PrefsStore

/**
 * Receives data-only messages sent by the Cloud Functions in /backend.
 * Who gets which message is decided by topic subscription (see PrefsStore),
 * so a person who turned a toggle off never receives that kind of alert.
 */
class ConnectMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        val data = message.data
        val type = data["type"] ?: return
        val channel = if (type == "live") Notifications.CH_LIVE else Notifications.CH_NEW
        Notifications.show(
            this,
            (data["eventId"] ?: type).hashCode(),
            data["title"] ?: "Exodus Community Connect",
            data["body"] ?: "",
            channel
        )
    }

    override fun onNewToken(token: String) {
        // Topic subscriptions are tied to the token; refresh them.
        PrefsStore(applicationContext).syncTopics()
    }
}
