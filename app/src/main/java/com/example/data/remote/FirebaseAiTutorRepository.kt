package com.example.data.remote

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

private const val TAG = "FirebaseAiTutor"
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

sealed interface AiTutorStreamEvent {
    data object Loading : AiTutorStreamEvent
    data class Streaming(val partialText: String) : AiTutorStreamEvent
    data class Success(val fullText: String) : AiTutorStreamEvent
    data class Error(val message: String) : AiTutorStreamEvent
}

class FirebaseAiTutorRepository {

    private fun buildSystemInstruction(): Content = content {
        text(
            "You are the official Student Hub AI Study Tutor for Ethiopian students (Grade 9-12 and University Freshman). " +
                "Explain concepts clearly with step-by-step derivations, formulas, and exam tips aligned with the Ethiopian Ministry of Education (MoE) curriculum. " +
                "Respond in the student's requested language (English, Amharic, or Afaan Oromoo) while keeping standard scientific terms clear."
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = buildSystemInstruction()
        )

    private val primaryModel: GenerativeModel by lazy {
        // gemini-4-hydrogen requires LOW/MEDIUM/HIGH (MINIMAL returns HTTP 400).
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel: GenerativeModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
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
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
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
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun streamTutorReply(
        question: String,
        historyPairs: List<Pair<Boolean, String>>,
        universityName: String,
        preferredLanguage: String
    ): Flow<AiTutorStreamEvent> = flow {
        emit(AiTutorStreamEvent.Loading)
        val chatHistory = historyPairs.takeLast(8).map { (isUser, text) ->
            content(if (isUser) "user" else "model") { text(text) }
        }
        val contextualPrompt = "Student University: $universityName | Preferred Language: $preferredLanguage\nQuestion: $question"

        try {
            val finalReply = runWithFallback { model ->
                val chat = model.startChat(history = chatHistory)
                val accumulated = StringBuilder()
                chat.sendMessageStream(contextualPrompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        emit(AiTutorStreamEvent.Streaming(accumulated.toString()))
                    }
                }
                accumulated.toString().trim()
            }
            if (finalReply.isNotBlank()) {
                emit(AiTutorStreamEvent.Success(finalReply))
            } else {
                emit(AiTutorStreamEvent.Error("AI Tutor returned an empty response. Please try rephrasing."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI Tutor request timed out after fallback", e)
            emit(AiTutorStreamEvent.Error("AI Tutor timed out. Please check your connection and try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI Logic error", e)
            emit(AiTutorStreamEvent.Error(e.localizedMessage ?: "AI Tutor request failed."))
        }
    }
}
