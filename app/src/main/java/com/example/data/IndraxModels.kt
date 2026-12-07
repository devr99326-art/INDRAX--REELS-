package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "IndraX Creator",
    val handle: String = "@indraxuser",
    val bio: String = "Dream Big | Create More • INDRAX Family",
    val email: String = "",
    val avatarUrl: String = "",
    val postsCount: Long = 0L,
    val followersCount: Long = 128L,
    val followingCount: Long = 42L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class UserReel(
    @DocumentId val id: String = "",
    val userId: String = "",
    val creatorName: String = "",
    val creatorHandle: String = "",
    val caption: String = "",
    val hashtags: String = "",
    val soundTitle: String = "Original Sound",
    val category: String = "For You",
    val accentHex: String = "#F5B700",
    val mediaUri: String = "",
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    val sharesCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ReelInteraction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val reelId: String = "",
    val title: String = "",
    val creatorHandle: String = "",
    val accentHex: String = "#F5B700",
    val liked: Boolean = false,
    val saved: Boolean = false,
    val lastComment: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class VaultItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = "Notes",
    val content: String = "",
    val sizeLabel: String = "1.2 KB",
    val pinned: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ShopOrder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val productId: String = "",
    val productName: String = "",
    val priceInr: Long = 0L,
    val quantity: Long = 1L,
    val status: String = "Confirmed",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class InboxItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val senderName: String = "",
    val senderHandle: String = "",
    val preview: String = "",
    val category: String = "System",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AiChatMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "user",
    val text: String = "",
    val mode: String = "Chat",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

// Unified Feed presentation model combining curated showcase reels & user Firestore reels
data class FeedReel(
    val id: String,
    val creatorName: String,
    val creatorHandle: String,
    val isVerified: Boolean,
    val caption: String,
    val hashtags: String,
    val soundTitle: String,
    val category: String,
    val accentHex: String,
    val secondaryHex: String,
    val mediaUri: String = "",
    val baseLikes: Long,
    val baseComments: Long,
    val baseShares: Long,
    val isUserOwned: Boolean = false,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false,
    val userComment: String = "",
)

data class ShopProduct(
    val id: String,
    val name: String,
    val subtitle: String,
    val category: String,
    val priceInr: Long,
    val rating: String,
    val badge: String,
    val accentHex: String,
)

data class BrowserBookmark(
    val title: String,
    val subtitle: String,
    val url: String,
)
