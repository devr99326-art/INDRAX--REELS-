package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "IndraxAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class IndraxAiService {

    private fun buildModel(modelName: String, level: ThinkingLevel, systemText: String): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content { text(systemText) },
        )

    private val assistantSystemPrompt =
        "You are IndraX AI ('Smarter Together'), the intelligent assistant inside the IndraX digital super-app " +
            "(Reels, Shop, Search, Browser, AI, Cloud Vault — Made in India, Beyond Limits. Beyond Digital.). " +
            "Be concise, helpful, upbeat, and practical. Support English and Hindi/Hinglish seamlessly when asked."

    private val primaryChatModel by lazy {
        buildModel("gemini-4-hydrogen", ThinkingLevel.LOW, assistantSystemPrompt)
    }

    private val fallbackChatModel by lazy {
        buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, assistantSystemPrompt)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryChatModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackChatModel) }
    }

    fun streamAssistantReply(
        userPrompt: String,
        mode: String,
        historyMessages: List<AiChatMessage>,
    ): Flow<String> = flow {
        val chatHistory: List<Content> = historyMessages.takeLast(10).map { msg ->
            content(if (msg.role == "model") "model" else "user") {
                text(msg.text)
            }
        }
        val modePrefix = when (mode) {
            "Reel Script" -> "[Mode: Viral Short-Form Reel Script & Hook] "
            "Shop Guide" -> "[Mode: Smart Shopping & Tech Advisor] "
            "Tech" -> "[Mode: Engineering & Digital Tech Expert] "
            else -> ""
        }
        val fullPrompt = "$modePrefix$userPrompt"

        val finalBuffer = StringBuilder()
        runWithFallback { model ->
            finalBuffer.clear()
            val chat = model.startChat(history = chatHistory)
            chat.sendMessageStream(fullPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    finalBuffer.append(delta)
                    emit(finalBuffer.toString())
                }
            }
        }
        if (finalBuffer.isEmpty()) {
            throw IllegalStateException("IndraX AI returned an empty response.")
        }
    }

    suspend fun generateReelCaption(topic: String, category: String): String {
        val prompt = "Write one punchy, engaging 1-2 line caption and 3-4 hashtags on the next line " +
            "for a short-form vertical Reel in the '$category' category about: $topic. " +
            "Return plain text with caption on line 1 and hashtags starting with # on line 2."
        val response = runWithFallback { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                chunk.text?.let { buf.append(it) }
            }
            buf.toString().trim()
        }
        if (response.isBlank()) {
            throw IllegalStateException("AI could not generate a caption right now.")
        }
        return response
    }
}
