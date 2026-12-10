package com.example.whatsappai

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.generationConfig

class GeminiManager(private val apiKey: String) {

    private val model = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = apiKey,
        generationConfig = generationConfig {
            temperature = 0.4f
            maxOutputTokens = 1024
        }
    )

    suspend fun summarizeAndReply(chatLog: String): String {
        val prompt = """
            یہ WhatsApp چیٹ کے پیغامات ہیں (اردو اسکرپٹ، رومن اردو، یا انگریزی میں):

            $chatLog

            ہدایات:
            1. پیغام کی زبان پہچانیں۔
            2. خلاصہ اسی زبان میں لکھیں (2-3 جملے) کہ کس نے کیا کہا۔
            3. پھر "جواب:" لکھ کر آخری پیغام کا مناسب جواب اسی زبان میں دیں۔
            4. صرف سادہ متن، کوئی Markdown، JSON، یا اسٹار نہیں۔
        """.trimIndent()

        return try {
            val response = model.generateContent(prompt)
            response.text?.ifBlank { "جواب دستیاب نہیں" } ?: "جواب دستیاب نہیں"
        } catch (e: Exception) {
            "خرابی: ${e.message}"
        }
    }
}
