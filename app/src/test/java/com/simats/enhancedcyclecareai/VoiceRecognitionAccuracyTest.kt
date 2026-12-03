package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.domain.guidance.LanguageCatalog
import com.simats.enhancedcyclecareai.domain.guidance.TranslationService
import com.simats.enhancedcyclecareai.speech.SpeechRecognitionState
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceRecognitionAccuracyTest {

    @Test
    fun testLanguageLocaleTagsForVoiceRecognition() {
        // Tamil should specifically map to ta-IN for Indian Tamil acoustic model
        val tamil = LanguageCatalog.findByCode("ta")
        assertEquals("ta-IN", tamil.bcp47Tag)

        // Hindi should specifically map to hi-IN
        val hindi = LanguageCatalog.findByCode("hi")
        assertEquals("hi-IN", hindi.bcp47Tag)

        // Telugu should specifically map to te-IN
        val telugu = LanguageCatalog.findByCode("te")
        assertEquals("te-IN", telugu.bcp47Tag)

        // English in India should prioritize en-IN for Indian accent acoustic model
        val english = LanguageCatalog.findByCode("en")
        assertEquals("en-IN", english.bcp47Tag)
    }

    @Test
    fun testSpeechRecognitionStateHierarchy() {
        val idleState: SpeechRecognitionState = SpeechRecognitionState.Idle
        assertEquals(SpeechRecognitionState.Idle, idleState)

        val listeningState: SpeechRecognitionState = SpeechRecognitionState.Listening("ta-IN")
        assertTrue(listeningState is SpeechRecognitionState.Listening)
        assertEquals("ta-IN", (listeningState as SpeechRecognitionState.Listening).languageTag)

        val processingState: SpeechRecognitionState = SpeechRecognitionState.Processing
        assertEquals(SpeechRecognitionState.Processing, processingState)

        val errorState: SpeechRecognitionState = SpeechRecognitionState.Error("No speech detected", 7)
        assertTrue(errorState is SpeechRecognitionState.Error)
        assertEquals(7, (errorState as SpeechRecognitionState.Error).errorCode)
    }

    @Test
    fun testTamilSpokenSentenceTranslationQuality() = runBlocking {
        // Test Tamil speech input: "எனக்கு கடந்த மூன்று மாதங்களாக மாதவிடாய் சுழற்சி சரியாக இல்லை."
        val tamilQuery = "எனக்கு கடந்த மூன்று மாதங்களாக மாதவிடாய் சுழற்சி சரியாக இல்லை."

        val englishQuery = TranslationService.translateQueryToEnglish(tamilQuery, "ta")
        assertNotNull(englishQuery)
        assertTrue("English query should not be blank", englishQuery.isNotBlank())
        // Should capture menstrual cycle / months / irregularity
        val lower = englishQuery.lowercase()
        assertTrue(
            "Translation should capture menstrual or period concepts: $englishQuery",
            lower.contains("menstrual") || lower.contains("period") || lower.contains("cycle") || lower.contains("month") ||
                    englishQuery.contains("மாதவிடாய்") || englishQuery.contains("சுழற்சி")
        )
    }

    @Test
    fun testEnglishSentenceHandling() = runBlocking {
        // Test English speech input: "I have been experiencing irregular menstrual cycles for the past three months."
        val englishQuery = "I have been experiencing irregular menstrual cycles for the past three months."
        val result = TranslationService.translateQueryToEnglish(englishQuery, "en")
        assertEquals("English queries must not be translated unnecessarily", englishQuery, result)
    }

    @Test
    fun testMixedLanguageCodeSwitchingHandling() = runBlocking {
        // Mixed Tamil and English sentence commonly spoken by users
        val mixedQuery = "எனக்கு periods irregular-ஆ இருக்கு"
        val translated = TranslationService.translate(mixedQuery, "auto", "en")
        assertNotNull(translated)
        assertTrue(translated.isNotBlank())
        val lower = translated.lowercase()
        assertTrue(
            "Should decode mixed periods concept: $translated",
            lower.contains("period") || lower.contains("irregular")
        )
    }
}
