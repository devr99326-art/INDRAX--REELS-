package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class IndraxRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun <T> wrapReadErrors(path: String, uid: String, op: OperationType, source: Flow<T>): Flow<T> =
        source.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(exceptionToLog, op, path)
            }
            throw error
        }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            wrapReadErrors(
                path = path,
                uid = userId,
                op = OperationType.GET,
                source = db.collection("users").document(userId)
                    .snapshots()
                    .map { snapshot ->
                        if (snapshot.exists()) {
                            snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        } else {
                            null
                        }
                    }
            )
        )
    }

    fun observeUserReels(userId: String): Flow<List<UserReel>> = flow {
        val path = "users/$userId/reels"
        emitAll(
            wrapReadErrors(
                path = path,
                uid = userId,
                op = OperationType.LIST,
                source = db.collection("users").document(userId).collection("reels")
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(UserReel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    }
            )
        )
    }

    fun observeReelInteractions(userId: String): Flow<List<ReelInteraction>> = flow {
        val path = "users/$userId/reel_interactions"
        emitAll(
            wrapReadErrors(
                path = path,
                uid = userId,
                op = OperationType.LIST,
                source = db.collection("users").document(userId).collection("reel_interactions")
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(ReelInteraction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
            )
        )
    }

    fun observeVaultItems(userId: String): Flow<List<VaultItem>> = flow {
        val path = "users/$userId/vault_items"
        emitAll(
            wrapReadErrors(
                path = path,
                uid = userId,
                op = OperationType.LIST,
                source = db.collection("users").document(userId).collection("vault_items")
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(VaultItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedWith(
                                compareByDescending<VaultItem> { it.pinned }
                                    .thenByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                            )
                    }
            )
        )
    }

    fun observeOrders(userId: String): Flow<List<ShopOrder>> = flow {
        val path = "users/$userId/orders"
        emitAll(
            wrapReadErrors(
                path = path,
                uid = userId,
                op = OperationType.LIST,
                source = db.collection("users").document(userId).collection("orders")
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(ShopOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    }
            )
        )
    }

    fun observeInbox(userId: String): Flow<List<InboxItem>> = flow {
        val path = "users/$userId/inbox"
        emitAll(
            wrapReadErrors(
                path = path,
                uid = userId,
                op = OperationType.LIST,
                source = db.collection("users").document(userId).collection("inbox")
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(InboxItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    }
            )
        )
    }

    fun observeAiMessages(userId: String): Flow<List<AiChatMessage>> = flow {
        val path = "users/$userId/ai_messages"
        emitAll(
            wrapReadErrors(
                path = path,
                uid = userId,
                op = OperationType.LIST,
                source = db.collection("users").document(userId).collection("ai_messages")
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(AiChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                    }
            )
        )
    }

    suspend fun ensureUserBootstrapped(firebaseUser: FirebaseUser?): Result<Unit> {
        val uid = firebaseUser?.uid ?: return Result.failure(IllegalStateException("Unauthenticated"))
        val profileRef = db.collection("users").document(uid)
        return try {
            val existingProfile = profileRef.get().await()
            if (!existingProfile.exists()) {
                val rawName = firebaseUser.displayName?.takeIf { it.isNotBlank() } ?: "IndraX Creator"
                val safeName = rawName.take(60)
                val cleanHandleBase = safeName.lowercase()
                    .replace(Regex("[^a-z0-9]"), "")
                    .ifBlank { "indraxcreator" }
                    .take(20)
                val safeHandle = "@$cleanHandleBase".take(32)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "handle" to safeHandle,
                    "bio" to "Dream Big | Create More • INDRAX Family",
                    "email" to firebaseUser.email?.take(120),
                    "avatarUrl" to firebaseUser.photoUrl?.toString()?.take(500),
                    "postsCount" to 0L,
                    "followersCount" to 128L,
                    "followingCount" to 42L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                profileRef.set(payload).await()

                val welcomeMsg = mapOf(
                    "userId" to uid,
                    "senderName" to "INDRAX Official",
                    "senderHandle" to "@IndraxOfficial",
                    "preview" to "Welcome to INDRAX! Explore Reels, Shop, Browser, Cloud Vault, and IndraX AI.",
                    "category" to "System",
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                db.collection("users").document(uid).collection("inbox")
                    .document("welcome_indrax").set(welcomeMsg).await()

                val starterNote = mapOf(
                    "userId" to uid,
                    "title" to "My IndraX Vision Notes",
                    "category" to "Notes",
                    "content" to "Beyond Limits. Beyond Digital.\nIdeas for upcoming IndraX Reels and creator projects.",
                    "sizeLabel" to "1.4 KB",
                    "pinned" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                db.collection("users").document(uid).collection("vault_items")
                    .document("starter_note").set(starterNote).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, profileRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(displayName: String, handle: String, bio: String): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().take(60)
            val normalizedHandle = handle.trim().let { if (it.startsWith("@")) it else "@$it" }.take(32)
            val cleanBio = bio.trim().take(220)
            require(cleanName.isNotEmpty()) { "Display name cannot be empty." }
            require(normalizedHandle.length >= 2) { "Handle must be at least 2 characters." }

            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "displayName" to cleanName,
                    "handle" to normalizedHandle,
                    "bio" to cleanBio,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createReel(
        creatorName: String,
        creatorHandle: String,
        caption: String,
        hashtags: String,
        soundTitle: String,
        category: String,
        accentHex: String,
        mediaUri: String,
    ): Result<Unit> {
        var docPath = "users/unknown/reels"
        return try {
            val uid = requireUserId()
            val cleanCaption = caption.trim().take(300)
            require(cleanCaption.isNotEmpty()) { "Caption is required." }
            val validCategory = category.takeIf {
                it in listOf("For You", "Following", "Trending", "Tech", "Creative")
            } ?: "For You"
            val docRef = db.collection("users").document(uid).collection("reels").document()
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "creatorName" to creatorName.trim().ifBlank { "IndraX Creator" }.take(60),
                "creatorHandle" to creatorHandle.trim().ifBlank { "@indraxuser" }.take(32),
                "caption" to cleanCaption,
                "hashtags" to hashtags.trim().take(150),
                "soundTitle" to soundTitle.trim().ifBlank { "Original Sound" }.take(80),
                "category" to validCategory,
                "accentHex" to accentHex.take(9).ifBlank { "#F5B700" },
                "mediaUri" to mediaUri.takeIf { it.isNotBlank() }?.take(1000),
                "likesCount" to 0L,
                "commentsCount" to 0L,
                "sharesCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }

            docRef.set(payload).await()
            db.collection("users").document(uid).update(
                mapOf(
                    "postsCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleReelReaction(
        reel: FeedReel,
        toggleLike: Boolean = false,
        toggleSave: Boolean = false,
        commentText: String? = null,
    ): Result<Unit> {
        var docPath = "users/unknown/reel_interactions/${reel.id}"
        return try {
            val uid = requireUserId()
            val safeId = reel.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
            val docRef = db.collection("users").document(uid)
                .collection("reel_interactions").document(safeId)
            docPath = docRef.path

            val existingSnap = docRef.get().await()
            val cleanComment = commentText?.trim()?.take(250)

            if (!existingSnap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "reelId" to safeId,
                    "title" to reel.caption.ifBlank { "IndraX Reel" }.take(160),
                    "creatorHandle" to reel.creatorHandle.ifBlank { "@indrax" }.take(32),
                    "accentHex" to reel.accentHex.take(9).ifBlank { "#F5B700" },
                    "liked" to toggleLike,
                    "saved" to toggleSave,
                    "lastComment" to cleanComment?.takeIf { it.isNotBlank() },
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val curLiked = existingSnap.getBoolean("liked") ?: false
                val curSaved = existingSnap.getBoolean("saved") ?: false
                val updates = mutableMapOf<String, Any>(
                    "liked" to if (toggleLike) !curLiked else curLiked,
                    "saved" to if (toggleSave) !curSaved else curSaved,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (!cleanComment.isNullOrBlank()) {
                    updates["lastComment"] = cleanComment
                }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addVaultItem(title: String, category: String, content: String): Result<Unit> {
        var docPath = "users/unknown/vault_items"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(100)
            val cleanContent = content.trim().take(2000)
            require(cleanTitle.isNotEmpty() && cleanContent.isNotEmpty()) {
                "Title and content are required."
            }
            val validCat = category.takeIf { it in listOf("Notes", "Scripts", "Links", "Media") } ?: "Notes"
            val bytes = (cleanTitle.length + cleanContent.length).coerceAtLeast(120)
            val sizeLabel = String.format("%.1f KB", bytes / 1024.0)
            val docRef = db.collection("users").document(uid).collection("vault_items").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to cleanTitle,
                    "category" to validCat,
                    "content" to cleanContent,
                    "sizeLabel" to sizeLabel,
                    "pinned" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleVaultPin(itemId: String, currentPinned: Boolean): Result<Unit> {
        var docPath = "users/unknown/vault_items/$itemId"
        return try {
            val uid = requireUserId()
            require(itemId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("vault_items").document(itemId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "pinned" to !currentPinned,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteVaultItem(itemId: String): Result<Unit> {
        var docPath = "users/unknown/vault_items/$itemId"
        return try {
            val uid = requireUserId()
            require(itemId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("vault_items").document(itemId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun placeShopOrder(product: ShopProduct, quantity: Int): Result<Unit> {
        var docPath = "users/unknown/orders"
        return try {
            val uid = requireUserId()
            val safeQty = quantity.coerceIn(1, 99).toLong()
            val docRef = db.collection("users").document(uid).collection("orders").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "productId" to product.id.take(64),
                    "productName" to product.name.take(100),
                    "priceInr" to product.priceInr,
                    "quantity" to safeQty,
                    "status" to "Confirmed",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            val inboxRef = db.collection("users").document(uid).collection("inbox").document()
            inboxRef.set(
                mapOf(
                    "userId" to uid,
                    "senderName" to "INDRAX Shop",
                    "senderHandle" to "@IndraxShop",
                    "preview" to "Order confirmed: ${safeQty}x ${product.name} (₹${product.priceInr * safeQty}).",
                    "category" to "Order",
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markInboxRead(messageId: String): Result<Unit> {
        var docPath = "users/unknown/inbox/$messageId"
        return try {
            val uid = requireUserId()
            require(messageId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("inbox").document(messageId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "read" to true,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addInboxNote(senderName: String, preview: String): Result<Unit> {
        var docPath = "users/unknown/inbox"
        return try {
            val uid = requireUserId()
            val cleanPreview = preview.trim().take(300)
            require(cleanPreview.isNotEmpty())
            val docRef = db.collection("users").document(uid).collection("inbox").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "senderName" to senderName.trim().ifBlank { "Creator Note" }.take(60),
                    "senderHandle" to "@indraxnote",
                    "preview" to cleanPreview,
                    "category" to "Creator",
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveAiMessage(role: String, text: String, mode: String): Result<Unit> {
        var docPath = "users/unknown/ai_messages"
        return try {
            val uid = requireUserId()
            val cleanText = text.trim().take(8000)
            require(cleanText.isNotEmpty())
            val validRole = if (role == "model") "model" else "user"
            val validMode = mode.takeIf {
                it in listOf("Chat", "Reel Script", "Shop Guide", "Tech")
            } ?: "Chat"
            val docRef = db.collection("users").document(uid).collection("ai_messages").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "role" to validRole,
                    "text" to cleanText,
                    "mode" to validMode,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun clearAiHistory(messageIds: List<String>): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unknown"}/ai_messages"
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            messageIds.take(400).forEach { id ->
                if (id.isNotBlank()) {
                    batch.delete(db.collection("users").document(uid).collection("ai_messages").document(id))
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
