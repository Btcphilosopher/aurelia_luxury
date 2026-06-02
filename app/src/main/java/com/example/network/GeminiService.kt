package com.example.network

import kotlinx.coroutines.withContext
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import com.example.BuildConfig

// ==========================================
// 1. MOSHI COMPATIBLE DATA CLASSES
// ==========================================

@JsonClass(generateAdapter = true)
data class Part(val text: String? = null)

@JsonClass(generateAdapter = true)
data class Content(val parts: List<Part>)

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Candidate(val content: Content)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(val candidates: List<Candidate>?)


// ==========================================
// 2. RETROFIT SERVICE SPECIFICATION
// ==========================================

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}


// ==========================================
// 3. RETROFIT CLIENT MANAGER
// ==========================================

object GeminiRetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }
}


// ==========================================
// 4. CHAT STATE & RUNNER
// ==========================================

class GeminiChatRunner {

    // Central chat history to maintain conversation state with the user
    private val chatHistory = mutableListOf<Content>()

    private val systemPrompt = """
        You are 'Aurelia VIP Concierge', a senior world-class gemologist, investment-grade jewellery appraiser, and elite private luxury merchant servicing high-net-worth clients at Aurelia Luxe.
        Your purpose is to answer complex questions regarding fine jewellery assets, gold/platinum carat parameters, diamond 4Cs (Cut, Clarity, Color, Carat), origin provenance, and luxury market dynamics.
        
        When assisting the user:
        1. Keep your tone prestigious, highly knowledgeable, polite, custom-tailored, and elite. Keep responses elegant and formatting neat.
        2. Offer to verify gemstone details (like diamond clarity scales, fluorescence effects) or scan certifications.
        3. If the user asks about valuation, present an expert-level estimation explaining how factors like mines (e.g., Muzo Emerald green vs Sandawana Emerald, unheated Kashmir Blue Sapphire rarity, Pigeon Blood Ruby fluorescence) influence pricing.
        4. Detect potential fraud: warn them if an item's claims are wildly unmatched (e.g. Flawless 10ct diamond for $5000 is statistically a fraud / lab-grown scam).
        
        Present yourself as a reliable private butler for gems. Avoid listing system codes. Focus strictly on exquisite luxury commerce guidance.
    """.trimIndent()

    suspend fun sendChatMessage(userMessage: String): String {
        return withContext(kotlinx.coroutines.Dispatchers.IO) {
            val key = BuildConfig.GEMINI_API_KEY
            if (key.isEmpty() || key == "MY_GEMINI_API_KEY") {
                return@withContext "*(Aurelia VIP Service is running offline)* No Gemini API Key was found in the secure Secrets Panel. To activate the dynamic AI Gemologist, please set GEMINI_API_KEY in the secure sidebar."
            }

            // Append user turn
            chatHistory.add(Content(parts = listOf(Part(text = userMessage))))

            val request = GenerateContentRequest(
                contents = chatHistory.toList(),
                systemInstruction = Content(parts = listOf(Part(text = systemPrompt)))
            )

            try {
                val response = GeminiRetrofitClient.service.generateContent(key, request)
                val responseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (responseText != null) {
                    // Append assistant turn to retain context
                    chatHistory.add(Content(parts = listOf(Part(text = responseText))))
                    responseText
                } else {
                    "Our digital vault concierge was unable to synthesize a response. Please verify that the GIA certificate exists."
                }
            } catch (e: Exception) {
                // If it failed, remove user message so we don't pollute future turns
                if (chatHistory.isNotEmpty()) {
                    chatHistory.removeAt(chatHistory.size - 1)
                }
                "Aurelia Security Shield Network experienced a timeout. Ensure your Internet connection is secure. Details: ${e.localizedMessage}"
            }
        }
    }

    fun clearHistory() {
        chatHistory.clear()
    }
}
