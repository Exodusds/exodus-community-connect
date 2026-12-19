package org.exodus.connect.data

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.UUID

interface EventRepository {
    /** Live-updating list of all events, oldest first. */
    fun events(): Flow<List<Event>>
    suspend fun save(event: Event)
    suspend fun delete(id: String)

    /** True when staff must sign in before editing (Firebase mode). */
    val requiresStaffLogin: Boolean
}

/** Real backend: Cloud Firestore. Updates reach every phone instantly. */
class FirestoreEventRepository : EventRepository {
    private val col get() = FirebaseFirestore.getInstance().collection("events")
    override val requiresStaffLogin = true

    override fun events(): Flow<List<Event>> = callbackFlow {
        val reg = col.orderBy("startMillis").addSnapshotListener { snap, _ ->
            val list = snap?.documents?.mapNotNull { d ->
                d.toObject(Event::class.java)?.copy(id = d.id)
            }
            if (list != null) trySend(list)
        }
        awaitClose { reg.remove() }
    }

    override suspend fun save(event: Event) {
        if (event.id.isBlank()) {
            col.add(event).await()
        } else {
            col.document(event.id).set(event).await()
        }
    }

    override suspend fun delete(id: String) {
        col.document(id).delete().await()
    }
}

/** Demo mode (no Firebase set up): sample events held in memory. */
class SampleEventRepository : EventRepository {
    override val requiresStaffLogin = false

    private fun at(month: Int, day: Int, hour: Int, minute: Int = 0): Long =
        LocalDateTime.of(2026, month, day, hour, minute)
            .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    private val state = MutableStateFlow(
        listOf(
            Event(
                id = "live1", title = "Community Liturgy and Brunch",
                startMillis = at(12, 17, 9), location = "Exodus Hub, Main Chapel & Hall",
                category = "Community & Worship", status = Event.STATUS_LIVE,
                photoUrl = "android.resource://org.exodus.connect/drawable/sample_live_photo",
                description = "Join us for liturgy followed by a shared brunch."
            ),
            Event(
                id = "a", title = "Seniors Connect", startMillis = at(12, 23, 10),
                location = "Exodus Hub, Social Room", category = "Social & Connection"
            ),
            Event(
                id = "b", title = "Community Liturgy and Brunch", startMillis = at(12, 24, 9),
                location = "Exodus Hub, Main Hall", category = "Community & Worship"
            ),
            Event(
                id = "c", title = "Community Dinner", startMillis = at(12, 26, 18),
                location = "Exodus Hub, Dining Room", category = "Social & Food"
            )
        )
    )

    override fun events(): Flow<List<Event>> = state

    override suspend fun save(event: Event) {
        val e = if (event.id.isBlank()) event.copy(id = UUID.randomUUID().toString()) else event
        state.update { list ->
            (list.filter { it.id != e.id } + e).sortedBy { it.startMillis }
        }
    }

    override suspend fun delete(id: String) {
        state.update { list -> list.filter { it.id != id } }
    }
}
