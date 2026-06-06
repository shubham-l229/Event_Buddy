package com.example.eventbuddy.DataRepo

import com.example.eventbuddy.models.Event
import com.example.eventbuddy.models.Group
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class EventRepository(private val db: FirebaseFirestore = FirebaseFirestore.getInstance()) {

    private val eventCollection = db.collection("events")
    private val groupCollection = db.collection("groups")

    suspend fun createEvent(event: Event): Result<Unit> {
        return try {
            val docRef = eventCollection.document()
            val eventWithId = event.copy(id = docRef.id)
            docRef.set(eventWithId).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getEvents(): Flow<List<Event>> = callbackFlow {
        val subscription = eventCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val events = snapshot.toObjects(Event::class.java)
                trySend(events)
            }
        }
        awaitClose { subscription.remove() }
    }

    fun getEventById(eventId: String): Flow<Event?> = callbackFlow {
        val subscription = eventCollection.document(eventId).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            trySend(snapshot?.toObject(Event::class.java))
        }
        awaitClose { subscription.remove() }
    }

    suspend fun createGroup(group: Group): Result<Unit> {
        return try {
            val docRef = groupCollection.document()
            val groupWithId = group.copy(id = docRef.id)
            docRef.set(groupWithId).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getGroupsForEvent(eventId: String): Flow<List<Group>> = callbackFlow {
        val subscription = groupCollection
            .whereEqualTo("eventId", eventId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val groups = snapshot.toObjects(Group::class.java)
                    trySend(groups)
                }
            }
        awaitClose { subscription.remove() }
    }

    suspend fun joinGroup(groupId: String, userId: String): Result<Unit> {
        return try {
            val groupDoc = groupCollection.document(groupId).get().await()
            val members = groupDoc.get("members") as? List<String> ?: emptyList()
            val maxSize = (groupDoc.getLong("maxSize") ?: 5).toInt()
            if (members.contains(userId)) return Result.success(Unit)
            if (members.size >= maxSize) return Result.failure(Exception("Group is full"))
            groupCollection.document(groupId)
                .update("members", members + userId)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun leaveGroup(groupId: String, userId: String): Result<Unit> {
        return try {
            val groupDoc = groupCollection.document(groupId).get().await()
            val members = groupDoc.get("members") as? List<String> ?: emptyList()
            if (members.contains(userId)) {
                groupCollection.document(groupId)
                    .update("members", members - userId)
                    .await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Check if the user is already in any group for this event
    suspend fun isUserInAnyGroup(eventId: String, userId: String): String? {
        return try {
            val snapshot = groupCollection
                .whereEqualTo("eventId", eventId)
                .get().await()
            val groups = snapshot.toObjects(Group::class.java)
            groups.find { it.members.contains(userId) }?.id
        } catch (e: Exception) {
            null
        }
    }

    suspend fun joinEventAsIndividual(eventId: String, userId: String): Result<Unit> {
        return try {
            eventCollection.document(eventId)
                .update(
                    "participants", FieldValue.arrayUnion(userId),
                    "interestedCount", FieldValue.increment(1)
                ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun leaveEventAsIndividual(eventId: String, userId: String): Result<Unit> {
        return try {
            eventCollection.document(eventId)
                .update(
                    "participants", FieldValue.arrayRemove(userId),
                    "interestedCount", FieldValue.increment(-1)
                ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
