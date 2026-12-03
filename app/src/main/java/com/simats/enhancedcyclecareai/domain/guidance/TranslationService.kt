package com.simats.enhancedcyclecareai.domain.guidance

import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.concurrent.TimeUnit

/**
 * High-performance, zero-API-key translation service supporting 100+ languages
 * for direct multilingual CycleCare AI conversations.
 */
object TranslationService {

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    /**
     * Translates the given text between source and target languages.
     * If sourceLang and targetLang are identical, or if target is empty, returns original text.
     * Preserves markdown bullets, linebreaks, and numbers.
     */
    suspend fun translate(
        text: String,
        sourceLang: String = "auto",
        targetLang: String
    ): String = withContext(Dispatchers.IO) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return@withContext text

        val target = targetLang.trim().lowercase()
        val source = sourceLang.trim().lowercase()

        // If target is English and source is English, return directly
        if (source == target || (source == "en" && target == "en")) {
            return@withContext text
        }

        try {
            val encodedQuery = URLEncoder.encode(trimmed, StandardCharsets.UTF_8.name())
            val url = "https://translate.googleapis.com/translate_a/single?client=gtx&sl=$source&tl=$target&dt=t&q=$encodedQuery"

            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "CycleCareAI-Android/2.0")
                .get()
                .build()

            val response = httpClient.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext text
            }

            val responseBody = response.body?.string() ?: return@withContext text
            val jsonElement = JsonParser.parseString(responseBody)
            if (!jsonElement.isJsonArray) return@withContext text
            val outerArray = jsonElement.asJsonArray
            if (outerArray.size() == 0 || !outerArray.get(0).isJsonArray) return@withContext text
            val sentencesArray = outerArray.get(0).asJsonArray

            val translatedBuilder = StringBuilder()
            for (i in 0 until sentencesArray.size()) {
                val sentenceElem = sentencesArray.get(i)
                if (sentenceElem.isJsonArray) {
                    val sentenceArr = sentenceElem.asJsonArray
                    if (sentenceArr.size() > 0 && !sentenceArr.get(0).isJsonNull) {
                        translatedBuilder.append(sentenceArr.get(0).asString)
                    }
                }
            }

            val finalResult = translatedBuilder.toString()
            if (finalResult.isNotBlank()) finalResult else text
        } catch (_: Exception) {
            // Graceful fallback to original text if offline or translation error occurs
            text
        }
    }

    /**
     * Translates a user query to English so the core domain knowledge engine can accurately match
     * ingredients, recipes, and symptoms.
     */
    suspend fun translateQueryToEnglish(query: String, userLangCode: String): String {
        if (userLangCode.equals("en", ignoreCase = true)) {
            return query
        }
        return translate(text = query, sourceLang = userLangCode, targetLang = "en")
    }

    /**
     * Returns a localized introductory greeting for the AI chatbox.
     */
    fun getLocalizedGreeting(languageCode: String): String {
        return when (languageCode.lowercase()) {
            "ta" -> "வணக்கம்! நான் உங்கள் CycleCare AI உதவியாளர். உணவு செய்முறைகள், சமையல் வழிமுறைகள், ஊட்டச்சத்து, மாதவிடாய் சுழற்சி ஆரோக்கியம் மற்றும் அறிகுறிகள் பற்றிய உங்கள் கேள்விகளுக்கு என்னால் உதவ முடியும். நீங்கள் என்ன கேட்க விரும்புகிறீர்கள்?"
            "hi" -> "नमस्ते! मैं आपका CycleCare AI सहायक हूँ। मैं भोजन के व्यंजनों, पकाने के निर्देशों, पोषण, मासिक धर्म स्वास्थ्य और लक्षणों में आपकी सहायता कर सकता हूँ। आप क्या पूछना चाहते हैं?"
            "te" -> "నమస్కారం! నేను మీ CycleCare AI సహాయకురాలిని. భోజన వంటకాలు, వంట సూచనలు, పోషకాహారం, ఋతు చక్ర ఆరోగ్యం మరియు లక్షణాల గురించి నేను మీకు సహాయం చేయగలను. మీరు ఏమి అడగాలనుకుంటున్నారు?"
            "kn" -> "ನಮಸ್ಕಾರ! ನಾನು ನಿಮ್ಮ CycleCare AI ಸಹಾಯಕ. ಊಟದ ಪಾಕವಿಧಾನಗಳು, ಅಡುಗೆ ಸೂಚನೆಗಳು, ಪೌಷ್ಟಿಕಾಂಶ, ಋತುಚಕ್ರದ ಆರೋಗ್ಯ ಮತ್ತು ರೋಗಲಕ್ಷಣಗಳ ಕುರಿತು ನಾನು ನಿಮಗೆ ಸಹಾಯ ಮಾಡಬಲ್ಲೆ. ನೀವು ಏನನ್ನು ಕೇಳಲು ಬಯಸುತ್ತೀರಿ?"
            "ml" -> "നമസ്കാരം! ഞാൻ നിങ്ങളുടെ CycleCare AI അസിസ്റ്റന്റാണ്. ഭക്ഷണ പാചകക്കുറിപ്പുകൾ, പാചക നിർദ്ദേശങ്ങൾ, പോഷകാഹാരം, ആർത്തവ ചക്ര ആരോഗ്യം എന്നിവയിൽ സഹായിക്കാൻ എനിക്ക് കഴിയും. നിങ്ങൾക്ക് എന്താണ് ചോദിക്കേണ്ടത്?"
            "bn" -> "হ্যালো! আমি আপনার CycleCare AI সহকারী। আমি খাবারের রেসিপি, রান্নার নির্দেশাবলী, পুষ্টি, মাসিক স্বাস্থ্য এবং লক্ষণ সংক্রান্ত বিষয়ে আপনাকে সাহায্য করতে পারি। আপনি কি জানতে চান?"
            "mr" -> "नमस्कार! मी आपला CycleCare AI सहाय्यक आहे. मी जेवणाच्या पाककृती, स्वयंपाकाच्या सूचना, पोषण आणि मासिक पाळीच्या आरोग्याबाबत मदत करू शकतो. आपल्याला काय विचारायचे आहे?"
            "gu" -> "નમસ્તે! હું તમારો CycleCare AI સહાયક છું. હું ભોજનની વાનગીઓ, રાંધવાની સૂચનાઓ, પોષણ અને માસિક ધર્મના સ્વાસ્થ્ય વિશે મદદ કરી શકું છું."
            "es" -> "¡Hola! Soy tu asistente de CycleCare AI. Puedo ayudarte con recetas de comidas, instrucciones de cocina, nutrición, salud menstrual y alivio de síntomas. ¿Qué te gustaría consultar?"
            "fr" -> "Bonjour! Je suis votre assistant CycleCare AI. Je peux vous aider avec des recettes, la nutrition, la santé menstruelle et le suivi des symptômes. Que souhaitez-vous demander?"
            "de" -> "Hallo! Ich bin Ihre CycleCare AI-Assistentin. Ich kann Ihnen bei Rezepten, Zubereitung, Ernährung und Menstruationsgesundheit helfen. Was möchten Sie wissen?"
            else -> "Hello! I am your CycleCare AI Assistant. I can help you with meal recipes, cooking instructions, ingredient substitutions, menstrual health questions, and symptom support. What would you like to ask?"
        }
    }
}
