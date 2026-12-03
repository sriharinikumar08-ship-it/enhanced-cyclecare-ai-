package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.domain.guidance.LanguageCatalog
import com.simats.enhancedcyclecareai.domain.guidance.TranslationService
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MultilingualAiAssistantTest {

    @Test
    fun testLanguageCatalogContainsRequiredLanguages() {
        val languages = LanguageCatalog.supportedLanguages
        val codes = languages.map { it.code }

        val expectedCodes = listOf(
            "en", "ta", "hi", "te", "kn", "ml", "bn", "mr",
            "gu", "pa", "ur", "or", "as", "es", "fr", "de",
            "ar", "pt", "zh", "ja", "ko"
        )

        for (expected in expectedCodes) {
            assertTrue("Expected language catalog to support $expected", codes.contains(expected))
        }

        // Check Tamil details
        val tamil = LanguageCatalog.findByCode("ta")
        assertEquals("Tamil", tamil.displayName)
        assertEquals("தமிழ்", tamil.nativeName)
        assertEquals("ta-IN", tamil.bcp47Tag)

        // Check Hindi details
        val hindi = LanguageCatalog.findByCode("hi")
        assertEquals("Hindi", hindi.displayName)
        assertEquals("हिन्दी", hindi.nativeName)
        assertEquals("hi-IN", hindi.bcp47Tag)

        // Check Telugu details
        val telugu = LanguageCatalog.findByCode("te")
        assertEquals("Telugu", telugu.displayName)
        assertEquals("తెలుగు", telugu.nativeName)
        assertEquals("te-IN", telugu.bcp47Tag)
    }

    @Test
    fun testNativeScriptDetectionOnDevice() {
        // Tamil
        val tamilDetected = LanguageCatalog.detectLanguage("எனக்கு வயிறு உப்புசமாக உள்ளது")
        assertNotNull(tamilDetected)
        assertEquals("ta", tamilDetected?.code)

        // Hindi
        val hindiDetected = LanguageCatalog.detectLanguage("बेसन चिल्ला कैसे बनाएं?")
        assertNotNull(hindiDetected)
        assertEquals("hi", hindiDetected?.code)

        // Telugu
        val teluguDetected = LanguageCatalog.detectLanguage("పోహా ఎలా తయారు చేయాలి?")
        assertNotNull(teluguDetected)
        assertEquals("te", teluguDetected?.code)

        // Kannada
        val kannadaDetected = LanguageCatalog.detectLanguage("ಇಡ್ಲಿ ಸಾಂಬಾರ್ ಪಾಕವಿಧಾನ")
        assertNotNull(kannadaDetected)
        assertEquals("kn", kannadaDetected?.code)

        // Malayalam
        val malayalamDetected = LanguageCatalog.detectLanguage("ഭക്ഷണ ക്രമം")
        assertNotNull(malayalamDetected)
        assertEquals("ml", malayalamDetected?.code)

        // Bengali
        val bengaliDetected = LanguageCatalog.detectLanguage("রান্নার রেসিপি")
        assertNotNull(bengaliDetected)
        assertEquals("bn", bengaliDetected?.code)

        // Gujarati
        val gujaratiDetected = LanguageCatalog.detectLanguage("વાનગી બનાવવાની રીત")
        assertNotNull(gujaratiDetected)
        assertEquals("gu", gujaratiDetected?.code)

        // Punjabi
        val punjabiDetected = LanguageCatalog.detectLanguage("ਰੈਸਿਪੀ ਦੱਸੋ")
        assertNotNull(punjabiDetected)
        assertEquals("pa", punjabiDetected?.code)
    }

    @Test
    fun testLocalizedGreetings() {
        val tamilGreeting = TranslationService.getLocalizedGreeting("ta")
        assertTrue(tamilGreeting.contains("வணக்கம்"))
        assertTrue(tamilGreeting.contains("CycleCare AI"))

        val hindiGreeting = TranslationService.getLocalizedGreeting("hi")
        assertTrue(hindiGreeting.contains("नमस्ते"))
        assertTrue(hindiGreeting.contains("CycleCare AI"))

        val teluguGreeting = TranslationService.getLocalizedGreeting("te")
        assertTrue(teluguGreeting.contains("నమస్కారం"))

        val spanishGreeting = TranslationService.getLocalizedGreeting("es")
        assertTrue(spanishGreeting.contains("¡Hola!"))
    }

    @Test
    fun testLiveTranslationNetworkCall() = runBlocking {
        // Translation from English to Tamil
        val translated = TranslationService.translate(
            text = "Healthy food for period wellness",
            sourceLang = "en",
            targetLang = "ta"
        )
        assertNotNull(translated)
        assertTrue("Translation should return text", translated.isNotBlank())
    }
}
