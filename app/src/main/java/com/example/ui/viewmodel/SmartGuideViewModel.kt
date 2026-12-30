package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CatalogPayload
import com.example.data.model.ChatMessage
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.util.UUID

private const val TAG = "SmartGuideViewModel"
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

data class SmartGuideUiState(
    val messages: List<ChatMessage> = listOf(
        ChatMessage(
            id = "welcome",
            isUser = false,
            text = "سلام! من راهنمای هوشمند «کافی نت آرسام» هستم.\nبگو چه کاری می‌خوای انجام بدی تا دقیق‌ترین خدمت، امکان دورکاری، مدارک مورد نیاز، زمان تقریبی و قیمت را بهت معرفی کنم.",
        )
    ),
    val isLoading: Boolean = false,
    val streamingText: String = "",
    val errorMessage: String? = null,
)

class SmartGuideViewModel : ViewModel() {
    private var currentCatalog: CatalogPayload = CatalogPayload()
    private var modelCatalogVersion: Int = -1
    private var cachedPrimary: GenerativeModel? = null
    private var cachedFallback: GenerativeModel? = null

    fun updateCatalog(catalog: CatalogPayload) {
        if (catalog.services.isEmpty()) return
        val signature = catalog.version * 1000 + catalog.services.size
        if (signature != modelCatalogVersion) {
            currentCatalog = catalog
            modelCatalogVersion = signature
            cachedPrimary = null
            cachedFallback = null
        } else {
            currentCatalog = catalog
        }
    }

    private fun buildSystemPromptContent(): Content {
        val summary = currentCatalog.services.joinToString("\n") { s ->
            val catTitle = currentCatalog.getCategoryById(s.categoryId)?.titleFa.orEmpty()
            val mode = if (s.isRemote) "دورکاری/غیرحضوری" else "نیاز به مراجعه"
            "- شناسه: ${s.id} | عنوان: ${s.titleFa} | دسته: $catTitle | $mode | هزینه: ${s.feeToman} تومان | زمان: ${s.turnaroundFa} | مدارک: ${s.requiredDocs.joinToString("، ")}"
        }
        return content {
            text(
                """
                تو «راهنمای هوشمند کافی نت آرسام» هستی — یک مشاور بسیار دقیق، ساده، صمیمی و حرفه‌ای به زبان فارسی.
                نکته مهم: کافی نت آرسام یک دفتر خدمات اینترنتی مستقل و غیردولتی است. هرگز ادعا نکن وابسته به سازمان دولتی خاصی هستی.
                فهرست زنده خدمات، قیمت‌ها و وضعیت دورکاری در اپلیکیشن کافی نت آرسام:
                $summary

                قوانین پاسخ‌دهی:
                - خیلی ساده، روان و قابل فهم حتی برای کاربران تازه‌کار توضیح بده.
                - همیشه کوتاه، دسته‌بندی‌شده و محترمانه پاسخ بده.
                - اگر کاربر درباره یکی از خدمات بالا سؤال کرد، امکان دورکاری، مدارک لازم، زمان انجام و هزینه را دقیق بگو.
                - اگر کاربر به رمز کارت بانکی یا رمز دوم اشاره کرد، حتماً هشدار بده که هرگز رمز بانکی ارسال نکند.
                - در پایان پاسخ یادآوری کن از دکمه زیر پیام وارد ثبت سفارش سه‌مرحله‌ای شود.
                """.trimIndent()
            )
        }
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = buildSystemPromptContent(),
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
        )

    private fun getPrimaryModel(): GenerativeModel =
        cachedPrimary ?: createModel("gemini-4-hydrogen", ThinkingLevel.LOW).also { cachedPrimary = it }

    private fun getFallbackModel(): GenerativeModel =
        cachedFallback ?: createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL).also { cachedFallback = it }

    private val chatHistory = mutableListOf<Content>()

    private val _uiState = MutableStateFlow(SmartGuideUiState())
    val uiState: StateFlow<SmartGuideUiState> = _uiState.asStateFlow()

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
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

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(getPrimaryModel()) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(getFallbackModel()) }
    }

    private fun detectSuggestedServiceId(query: String, reply: String): String? {
        val combined = "$query $reply"
        // Dynamic match against live catalog services first
        val exactMatch = currentCatalog.services.firstOrNull { s ->
            combined.contains(s.shortTitleFa) || combined.contains(s.titleFa)
        }
        if (exactMatch != null) return exactMatch.id

        return when {
            combined.contains("خلافی") -> "car_violation"
            combined.contains("تعویض پلاک") -> "plate_appointment"
            combined.contains("عوارض") -> "freeway_toll"
            combined.contains("کنکور") || combined.contains("دانشگاه") -> "university_registration"
            combined.contains("تأییدیه تحصیلی") || combined.contains("مدارک تحصیلی") -> "edu_doc_inquiry"
            combined.contains("ثنا") -> "sana_registration"
            combined.contains("سوء پیشینه") -> "criminal_record"
            combined.contains("چک صیادی") -> "sayadi_check"
            combined.contains("بیمه") -> "insurance_history"
            combined.contains("اظهارنامه") || combined.contains("مالیات") -> "tax_return"
            combined.contains("هواپیما") || combined.contains("پرواز") -> "flight_ticket"
            combined.contains("قطار") -> "train_ticket"
            combined.contains("رزومه") -> "resume_design"
            combined.contains("ترجمه") -> "translation_prep"
            combined.contains("یارانه") -> "subsidy_inquiry"
            else -> currentCatalog.services.firstOrNull()?.id
        }
    }

    fun sendMessage(userInput: String) {
        val text = userInput.trim()
        if (text.isEmpty() || _uiState.value.isLoading) return

        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = text,
        )
        _uiState.update {
            it.copy(
                messages = it.messages + userMsg,
                isLoading = true,
                streamingText = "",
                errorMessage = null,
            )
        }

        viewModelScope.launch {
            try {
                val replyText = runWithFallback { model ->
                    val chat = model.startChat(history = chatHistory.toList())
                    val buffer = StringBuilder()
                    chat.sendMessageStream(text).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            _uiState.update { it.copy(streamingText = buffer.toString()) }
                        }
                    }
                    buffer.toString()
                }

                if (replyText.isNotBlank()) {
                    chatHistory.add(content("user") { text(text) })
                    chatHistory.add(content("model") { text(replyText) })
                    val suggestedId = detectSuggestedServiceId(text, replyText)
                    val modelMsg = ChatMessage(
                        id = UUID.randomUUID().toString(),
                        isUser = false,
                        text = replyText.trim(),
                        suggestedServiceId = suggestedId,
                    )
                    _uiState.update {
                        it.copy(
                            messages = it.messages + modelMsg,
                            isLoading = false,
                            streamingText = "",
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            streamingText = "",
                            errorMessage = "پاسخ خالی از راهنمای هوشمند دریافت شد. لطفاً دوباره تلاش کنید.",
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "SmartGuide timed out", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        streamingText = "",
                        errorMessage = "زمان پاسخ‌گویی به پایان رسید. لطفاً اتصال اینترنت خود را بررسی کرده و دوباره تلاش کنید.",
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "SmartGuide failed", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        streamingText = "",
                        errorMessage = e.localizedMessage
                            ?: "خطا در برقراری ارتباط با راهنمای هوشمند. لطفاً کمی بعد دوباره امتحان کنید.",
                    )
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun resetConversation() {
        chatHistory.clear()
        _uiState.value = SmartGuideUiState()
    }
}
