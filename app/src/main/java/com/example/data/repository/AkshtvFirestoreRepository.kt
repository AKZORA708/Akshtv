package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.example.domain.model.ContentReport
import com.example.domain.model.HeroBanner
import com.example.domain.model.MovieItem
import com.example.domain.model.OttContent
import com.example.domain.model.UserProfile
import com.example.domain.model.WatchHistoryEntry
import com.example.domain.model.WatchlistEntry
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class AkshtvFirestoreRepository(context: Context) {

    private val databaseId: String = context.getString(R.string.firestore_database_id)
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(databaseId)
    private val estimate = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE

    private fun safeDocId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "item" }

    // --- Admin verification ---
    suspend fun checkIsAdmin(user: FirebaseUser): Boolean {
        val emailMatch = user.email.equals("kumarlover4205@gmail.com", ignoreCase = true) && user.isEmailVerified
        if (emailMatch) return true
        return try {
            db.collection("admins").document(user.uid).get().await().exists()
        } catch (e: Exception) {
            Log.w("Firestore", "Admin lookup skipped: ${e.message}")
            false
        }
    }

    // --- User Profile ---
    suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> = runCatching {
        val ref = db.collection("users").document(user.uid)
        val snap = ref.get().await()
        if (!snap.exists()) {
            val data = mapOf<String, Any?>(
                "userId" to user.uid,
                "name" to (user.displayName?.trim()?.take(80)?.ifBlank { "AKSHTV Viewer" } ?: "AKSHTV Viewer"),
                "email" to (user.email?.trim()?.take(160)?.ifBlank { "viewer@akshtv.app" } ?: "viewer@akshtv.app"),
                "avatarUrl" to user.photoUrl?.toString()?.take(600),
                "preferredLanguage" to "en",
                "favouriteGenres" to emptyList<String>(),
                "notificationsEnabled" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(data).await()
        }
    }.onFailure { handleFirestoreError(it, OperationType.WRITE, "users/${user.uid}") }

    fun observeUserProfile(uid: String): Flow<UserProfile?> = callbackFlow {
        val reg: ListenerRegistration = db.collection("users").document(uid)
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.GET, "users/$uid")
                    close(error)
                    return@addSnapshotListener
                }
                val profile = snap?.toObject(UserProfile::class.java)
                trySend(profile)
            }
        awaitClose { reg.remove() }
    }

    suspend fun updateUserPreferences(
        uid: String,
        preferredLanguage: String? = null,
        notificationsEnabled: Boolean? = null,
        favouriteGenres: List<String>? = null
    ): Result<Unit> = runCatching {
        val updates = mutableMapOf<String, Any>(
            "updatedAt" to FieldValue.serverTimestamp()
        )
        preferredLanguage?.takeIf { it in setOf("en", "hi", "ta", "te", "mr") }?.let {
            updates["preferredLanguage"] = it
        }
        notificationsEnabled?.let { updates["notificationsEnabled"] = it }
        favouriteGenres?.let { updates["favouriteGenres"] = it.take(10) }
        db.collection("users").document(uid).update(updates).await()
        Unit
    }.onFailure { handleFirestoreError(it, OperationType.UPDATE, "users/$uid") }

    // --- Watchlist ---
    fun observeWatchlist(uid: String): Flow<List<WatchlistEntry>> = callbackFlow {
        val reg = db.collection("users").document(uid).collection("watchlist")
            .orderBy("addedAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.LIST, "users/$uid/watchlist")
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { doc ->
                    doc.toObject(WatchlistEntry::class.java)?.copy(
                        id = doc.id,
                        addedAt = doc.getTimestamp("addedAt", estimate)
                    )
                }.orEmpty()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    suspend fun toggleWatchlist(uid: String, content: OttContent, currentlySaved: Boolean): Result<Unit> =
        runCatching {
            val docId = safeDocId(content.id)
            val ref = db.collection("users").document(uid).collection("watchlist").document(docId)
            if (currentlySaved) {
                ref.delete().await()
            } else {
                val payload = mapOf<String, Any?>(
                    "userId" to uid,
                    "contentId" to docId,
                    "title" to content.title.take(160).ifBlank { "Untitled" },
                    "mediaType" to content.mediaType.value,
                    "posterUrl" to content.posterUrl?.take(600),
                    "backdropUrl" to content.backdropUrl?.take(600),
                    "releaseYear" to content.releaseYear.coerceIn(0, 2035).toLong(),
                    "rating" to content.rating.coerceIn(0.0, 10.0),
                    "accessType" to content.accessType.value,
                    "addedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
            }
            Unit
        }.onFailure {
            handleFirestoreError(it, OperationType.WRITE, "users/$uid/watchlist/${safeDocId(content.id)}")
        }

    // --- Watch History / Continue Watching ---
    fun observeWatchHistory(uid: String): Flow<List<WatchHistoryEntry>> = callbackFlow {
        val reg = db.collection("users").document(uid).collection("history")
            .orderBy("lastWatchedAt", Query.Direction.DESCENDING)
            .limit(30)
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.LIST, "users/$uid/history")
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val items = snap?.documents?.mapNotNull { doc ->
                    doc.toObject(WatchHistoryEntry::class.java)?.copy(
                        id = doc.id,
                        lastWatchedAt = doc.getTimestamp("lastWatchedAt", estimate)
                    )
                }.orEmpty()
                trySend(items)
            }
        awaitClose { reg.remove() }
    }

    suspend fun saveWatchProgress(
        uid: String,
        content: OttContent,
        progressMs: Long,
        durationMs: Long
    ): Result<Unit> = runCatching {
        val docId = safeDocId(content.id)
        val payload = mapOf<String, Any?>(
            "userId" to uid,
            "contentId" to docId,
            "title" to content.title.take(160).ifBlank { "Untitled" },
            "mediaType" to content.mediaType.value,
            "posterUrl" to content.posterUrl?.take(600),
            "streamUrl" to content.streamUrl?.take(800),
            "progressMs" to progressMs.coerceAtLeast(0L),
            "durationMs" to durationMs.coerceAtLeast(0L),
            "lastWatchedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null }
        db.collection("users").document(uid).collection("history").document(docId).set(payload).await()
        Unit
    }.onFailure {
        handleFirestoreError(it, OperationType.WRITE, "users/$uid/history/${safeDocId(content.id)}")
    }

    // --- Catalog Movies (Admin Managed) ---
    fun observeCatalogMovies(): Flow<List<MovieItem>> = callbackFlow {
        val reg = db.collection("movies")
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.LIST, "movies")
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { doc ->
                    doc.toObject(MovieItem::class.java)?.copy(id = doc.id)
                }.orEmpty()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    suspend fun saveMovie(item: MovieItem, existingId: String? = null): Result<Unit> = runCatching {
        val uid = Firebase.auth.currentUser?.uid ?: error("Sign in required")
        val docRef = if (existingId.isNullOrBlank()) {
            db.collection("movies").document()
        } else {
            db.collection("movies").document(safeDocId(existingId))
        }
        val payload = mutableMapOf<String, Any?>(
            "title" to item.title.trim().take(140),
            "description" to item.description.trim().take(2000),
            "mediaType" to item.mediaType,
            "posterUrl" to item.posterUrl?.trim()?.takeIf { it.isNotEmpty() }?.take(600),
            "backdropUrl" to item.backdropUrl?.trim()?.takeIf { it.isNotEmpty() }?.take(600),
            "streamUrl" to item.streamUrl?.trim()?.takeIf { it.isNotEmpty() }?.take(800),
            "trailerUrl" to item.trailerUrl?.trim()?.takeIf { it.isNotEmpty() }?.take(600),
            "releaseYear" to item.releaseYear.coerceIn(1888L, 2035L),
            "runtimeMinutes" to item.runtimeMinutes.coerceIn(0L, 1200L),
            "rating" to item.rating.coerceIn(0.0, 10.0),
            "ratingSource" to item.ratingSource.ifBlank { "AKSHTV Catalog" }.take(60),
            "genres" to item.genres.take(8),
            "director" to item.director.take(120),
            "language" to item.language.ifBlank { "en" }.take(40),
            "accessType" to item.accessType,
            "providerId" to item.providerId?.takeIf { it.isNotBlank() }?.take(60),
            "officialWatchUrl" to item.officialWatchUrl?.takeIf { it.isNotBlank() }?.take(800),
            "featured" to item.featured,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (existingId.isNullOrBlank()) {
            payload["createdBy"] = uid
            payload["createdAt"] = FieldValue.serverTimestamp()
            docRef.set(payload.filterValues { it != null }).await()
        } else {
            docRef.update(payload.filterValues { it != null }).await()
        }
        Unit
    }.onFailure { handleFirestoreError(it, OperationType.WRITE, "movies") }

    suspend fun deleteMovie(movieId: String): Result<Unit> = runCatching {
        db.collection("movies").document(safeDocId(movieId)).delete().await()
        Unit
    }.onFailure { handleFirestoreError(it, OperationType.DELETE, "movies/$movieId") }

    // --- Hero Banners (Admin Managed) ---
    fun observeBanners(): Flow<List<HeroBanner>> = callbackFlow {
        val reg = db.collection("banners")
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.LIST, "banners")
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { doc ->
                    doc.toObject(HeroBanner::class.java)?.copy(id = doc.id)
                }.orEmpty()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    suspend fun saveBanner(banner: HeroBanner, existingId: String? = null): Result<Unit> = runCatching {
        val docRef = if (existingId.isNullOrBlank()) {
            db.collection("banners").document()
        } else {
            db.collection("banners").document(safeDocId(existingId))
        }
        val payload = mutableMapOf<String, Any?>(
            "title" to banner.title.trim().take(140),
            "subtitle" to banner.subtitle.trim().take(300),
            "imageUrl" to banner.imageUrl.trim().take(800),
            "contentId" to banner.contentId.trim().take(128).ifBlank { "open_big_buck_bunny" },
            "active" to banner.active,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (existingId.isNullOrBlank()) {
            payload["createdAt"] = FieldValue.serverTimestamp()
            docRef.set(payload.filterValues { it != null }).await()
        } else {
            docRef.update(payload.filterValues { it != null }).await()
        }
        Unit
    }.onFailure { handleFirestoreError(it, OperationType.WRITE, "banners") }

    suspend fun deleteBanner(bannerId: String): Result<Unit> = runCatching {
        db.collection("banners").document(safeDocId(bannerId)).delete().await()
        Unit
    }.onFailure { handleFirestoreError(it, OperationType.DELETE, "banners/$bannerId") }

    // --- Reports ---
    suspend fun submitReport(
        uid: String,
        contentId: String,
        contentTitle: String,
        reason: String
    ): Result<Unit> = runCatching {
        val payload = mapOf(
            "userId" to uid,
            "contentId" to safeDocId(contentId),
            "contentTitle" to contentTitle.trim().take(160).ifBlank { "Untitled" },
            "reason" to reason.trim().take(500),
            "status" to "OPEN",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("reports").document().set(payload).await()
        Unit
    }.onFailure { handleFirestoreError(it, OperationType.CREATE, "reports") }

    fun observeReports(uid: String, isAdmin: Boolean): Flow<List<ContentReport>> = callbackFlow {
        val query = if (isAdmin) {
            db.collection("reports").orderBy("createdAt", Query.Direction.DESCENDING).limit(100)
        } else {
            db.collection("reports")
                .whereEqualTo("userId", uid)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
        }
        val reg = query.addSnapshotListener { snap, error ->
            if (error != null) {
                handleFirestoreError(error, OperationType.LIST, "reports")
                trySend(emptyList())
                return@addSnapshotListener
            }
            val list = snap?.documents?.mapNotNull { doc ->
                doc.toObject(ContentReport::class.java)?.copy(id = doc.id)
            }.orEmpty()
            trySend(list)
        }
        awaitClose { reg.remove() }
    }

    suspend fun updateReportStatus(reportId: String, status: String): Result<Unit> = runCatching {
        require(status in setOf("OPEN", "RESOLVED", "DISMISSED"))
        db.collection("reports").document(safeDocId(reportId))
            .update(
                mapOf(
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        Unit
    }.onFailure { handleFirestoreError(it, OperationType.UPDATE, "reports/$reportId") }
}
