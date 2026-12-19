package org.exodus.connect

import android.app.Application
import com.google.firebase.FirebaseApp
import org.exodus.connect.data.EventRepository
import org.exodus.connect.data.FirestoreEventRepository
import org.exodus.connect.data.PrefsStore
import org.exodus.connect.data.SampleEventRepository
import org.exodus.connect.notify.Notifications

class ConnectApp : Application() {
    lateinit var repo: EventRepository
        private set
    lateinit var prefs: PrefsStore
        private set

    override fun onCreate() {
        super.onCreate()
        Notifications.createChannels(this)
        prefs = PrefsStore(this)
        // Firebase starts itself only when google-services.json is present.
        val firebaseReady = FirebaseApp.getApps(this).isNotEmpty()
        repo = if (firebaseReady) FirestoreEventRepository() else SampleEventRepository()
        prefs.syncTopics()
    }
}
