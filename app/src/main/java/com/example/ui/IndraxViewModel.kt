package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiChatMessage
import com.example.data.FeedReel
import com.example.data.InboxItem
import com.example.data.IndraxAiService
import com.example.data.IndraxCatalog
import com.example.data.IndraxRepository
import com.example.data.ReelInteraction
import com.example.data.ShopOrder
import com.example.data.ShopProduct
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.UserReel
import com.example.data.VaultItem
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AiStreamState {
    data object Idle : AiStreamState
    data object Loading : AiStreamState
    data class Streaming(val text: String) : AiStreamState
    data class Error(val message: String) : AiStreamState
}

data class CartEntry(
    val product: ShopProduct,
    val quantity: Int,
)

class IndraxViewModel(
    private val repository: IndraxRepository,
    private val aiService: IndraxAiService,
    private val currentUserId: String,
) : ViewModel() {

    init {
        viewModelScope.launch {
            repository.ensureUserBootstrapped(Firebase.auth.currentUser)
        }
    }

    private fun <T> Flow<T>.toUiState(label: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading,
            )

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeProfile(currentUserId).toUiState("profile")

    val userReelsState: StateFlow<UiState<List<UserReel>>> =
        repository.observeUserReels(currentUserId).toUiState("user reels")

    val interactionsState: StateFlow<UiState<List<ReelInteraction>>> =
        repository.observeReelInteractions(currentUserId).toUiState("interactions")

    val feedReelsState: StateFlow<UiState<List<FeedReel>>> =
        combine(
            repository.observeUserReels(currentUserId),
            repository.observeReelInteractions(currentUserId),
        ) { userReels, interactions ->
            val interactionMap = interactions.associateBy { it.reelId }
            val mappedUserReels = userReels.map { reel ->
                val inter = interactionMap[reel.id]
                val liked = inter?.liked == true
                val saved = inter?.saved == true
                FeedReel(
                    id = reel.id,
                    creatorName = reel.creatorName,
                    creatorHandle = reel.creatorHandle,
                    isVerified = true,
                    caption = reel.caption,
                    hashtags = reel.hashtags,
                    soundTitle = reel.soundTitle,
                    category = reel.category,
                    accentHex = reel.accentHex,
                    secondaryHex = "#0A1124",
                    mediaUri = reel.mediaUri,
                    baseLikes = reel.likesCount + if (liked) 1L else 0L,
                    baseComments = reel.commentsCount + if (!inter?.lastComment.isNullOrBlank()) 1L else 0L,
                    baseShares = reel.sharesCount,
                    isUserOwned = true,
                    isLiked = liked,
                    isSaved = saved,
                    userComment = inter?.lastComment.orEmpty(),
                )
            }
            val mappedShowcase = IndraxCatalog.showcaseReels.map { reel ->
                val inter = interactionMap[reel.id]
                val liked = inter?.liked == true
                val saved = inter?.saved == true
                reel.copy(
                    baseLikes = reel.baseLikes + if (liked) 1L else 0L,
                    baseComments = reel.baseComments + if (!inter?.lastComment.isNullOrBlank()) 1L else 0L,
                    isLiked = liked,
                    isSaved = saved,
                    userComment = inter?.lastComment.orEmpty(),
                )
            }
            mappedUserReels + mappedShowcase
        }.toUiState("feed")

    val vaultState: StateFlow<UiState<List<VaultItem>>> =
        repository.observeVaultItems(currentUserId).toUiState("cloud vault")

    val ordersState: StateFlow<UiState<List<ShopOrder>>> =
        repository.observeOrders(currentUserId).toUiState("orders")

    val inboxState: StateFlow<UiState<List<InboxItem>>> =
        repository.observeInbox(currentUserId).toUiState("inbox")

    val aiMessagesState: StateFlow<UiState<List<AiChatMessage>>> =
        repository.observeAiMessages(currentUserId).toUiState("ai chat")

    private val _aiStreamState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val aiStreamState: StateFlow<AiStreamState> = _aiStreamState.asStateFlow()

    private val _cartItems = MutableStateFlow<List<CartEntry>>(emptyList())
    val cartItems: StateFlow<List<CartEntry>> = _cartItems.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _aiCaptionLoading = MutableStateFlow(false)
    val aiCaptionLoading: StateFlow<Boolean> = _aiCaptionLoading.asStateFlow()

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun toggleLike(reel: FeedReel) {
        viewModelScope.launch {
            repository.toggleReelReaction(reel, toggleLike = true)
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Unable to update like." }
        }
    }

    fun toggleSave(reel: FeedReel) {
        viewModelScope.launch {
            repository.toggleReelReaction(reel, toggleSave = true)
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Unable to update bookmark." }
        }
    }

    fun addComment(reel: FeedReel, comment: String) {
        val clean = comment.trim()
        if (clean.isBlank()) return
        viewModelScope.launch {
            repository.toggleReelReaction(reel, commentText = clean)
                .onSuccess { _statusBanner.value = "Comment added" }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to post comment." }
        }
    }

    fun publishReel(
        caption: String,
        hashtags: String,
        soundTitle: String,
        category: String,
        accentHex: String,
        mediaUri: String,
        onComplete: () -> Unit,
    ) {
        val profile = (profileState.value as? UiState.Success)?.data
        val creatorName = profile?.displayName ?: Firebase.auth.currentUser?.displayName ?: "IndraX Creator"
        val creatorHandle = profile?.handle ?: "@indraxuser"
        viewModelScope.launch {
            repository.createReel(
                creatorName = creatorName,
                creatorHandle = creatorHandle,
                caption = caption,
                hashtags = hashtags,
                soundTitle = soundTitle,
                category = category,
                accentHex = accentHex,
                mediaUri = mediaUri,
            ).onSuccess {
                _statusBanner.value = "Reel published to IndraX!"
                onComplete()
            }.onFailure {
                _statusBanner.value = it.localizedMessage ?: "Could not publish reel."
            }
        }
    }

    fun generateCaptionWithAi(topic: String, category: String, onResult: (String, String) -> Unit) {
        if (topic.isBlank()) {
            _statusBanner.value = "Enter a short topic or idea first."
            return
        }
        viewModelScope.launch {
            _aiCaptionLoading.value = true
            try {
                val raw = aiService.generateReelCaption(topic, category)
                val lines = raw.lines().map { it.trim() }.filter { it.isNotEmpty() }
                val cap = lines.firstOrNull().orEmpty()
                val tags = lines.drop(1).joinToString(" ").ifBlank { "#INDRAX #MadeInIndia #Creators" }
                onResult(cap, tags)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI caption timed out", e)
                _statusBanner.value = "AI caption timed out. Please try again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI caption generation failed", e)
                _statusBanner.value = e.localizedMessage ?: "IndraX AI could not generate caption."
            } finally {
                _aiCaptionLoading.value = false
            }
        }
    }

    fun updateProfile(displayName: String, handle: String, bio: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.updateProfile(displayName, handle, bio)
                .onSuccess {
                    _statusBanner.value = "Profile updated"
                    onSuccess()
                }
                .onFailure {
                    _statusBanner.value = it.localizedMessage ?: "Failed to update profile."
                }
        }
    }

    fun addVaultItem(title: String, category: String, content: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.addVaultItem(title, category, content)
                .onSuccess {
                    _statusBanner.value = "Saved to IndraX Cloud Vault"
                    onSuccess()
                }
                .onFailure {
                    _statusBanner.value = it.localizedMessage ?: "Failed to save vault item."
                }
        }
    }

    fun toggleVaultPin(item: VaultItem) {
        viewModelScope.launch {
            repository.toggleVaultPin(item.id, item.pinned)
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to update pin." }
        }
    }

    fun deleteVaultItem(itemId: String) {
        viewModelScope.launch {
            repository.deleteVaultItem(itemId)
                .onSuccess { _statusBanner.value = "Removed from Cloud Vault" }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to delete item." }
        }
    }

    fun addToCart(product: ShopProduct) {
        val current = _cartItems.value.toMutableList()
        val idx = current.indexOfFirst { it.product.id == product.id }
        if (idx >= 0) {
            current[idx] = current[idx].copy(quantity = (current[idx].quantity + 1).coerceAtMost(99))
        } else {
            current.add(CartEntry(product, 1))
        }
        _cartItems.value = current
        _statusBanner.value = "${product.name} added to cart"
    }

    fun removeFromCart(productId: String) {
        _cartItems.value = _cartItems.value.filterNot { it.product.id == productId }
    }

    fun checkoutCart(onSuccess: () -> Unit) {
        val entries = _cartItems.value
        if (entries.isEmpty()) return
        viewModelScope.launch {
            var allOk = true
            for (entry in entries) {
                val res = repository.placeShopOrder(entry.product, entry.quantity)
                if (res.isFailure) {
                    allOk = false
                    _statusBanner.value = res.exceptionOrNull()?.localizedMessage ?: "Order failed."
                    break
                }
            }
            if (allOk) {
                _cartItems.value = emptyList()
                _statusBanner.value = "Order placed! Check Inbox & Orders."
                onSuccess()
            }
        }
    }

    fun markInboxRead(item: InboxItem) {
        if (item.read) return
        viewModelScope.launch {
            repository.markInboxRead(item.id)
        }
    }

    fun addInboxNote(title: String, note: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.addInboxNote(title, note)
                .onSuccess {
                    _statusBanner.value = "Note added to Inbox"
                    onSuccess()
                }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to save note." }
        }
    }

    fun sendAiPrompt(prompt: String, mode: String) {
        val cleanPrompt = prompt.trim()
        if (cleanPrompt.isEmpty() || _aiStreamState.value is AiStreamState.Loading || _aiStreamState.value is AiStreamState.Streaming) {
            return
        }
        val history = (aiMessagesState.value as? UiState.Success)?.data ?: emptyList()
        viewModelScope.launch {
            _aiStreamState.value = AiStreamState.Loading
            repository.saveAiMessage("user", cleanPrompt, mode)
            try {
                var finalReply = ""
                aiService.streamAssistantReply(cleanPrompt, mode, history).collect { partial ->
                    finalReply = partial
                    _aiStreamState.value = AiStreamState.Streaming(partial)
                }
                if (finalReply.isNotBlank()) {
                    repository.saveAiMessage("model", finalReply, mode)
                }
                _aiStreamState.value = AiStreamState.Idle
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "IndraX AI timed out", e)
                _aiStreamState.value = AiStreamState.Error("IndraX AI timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "IndraX AI failed", e)
                _aiStreamState.value = AiStreamState.Error(e.localizedMessage ?: "IndraX AI encountered an error.")
            }
        }
    }

    fun clearAiError() {
        if (_aiStreamState.value is AiStreamState.Error) {
            _aiStreamState.value = AiStreamState.Idle
        }
    }

    fun clearAiChat() {
        val ids = (aiMessagesState.value as? UiState.Success)?.data?.map { it.id }.orEmpty()
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.clearAiHistory(ids)
                .onSuccess { _statusBanner.value = "AI chat cleared" }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Could not clear chat." }
        }
    }

    private companion object {
        const val TAG = "IndraxVM"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
