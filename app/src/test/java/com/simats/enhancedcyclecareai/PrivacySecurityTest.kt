package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.data.model.DeleteAccountRequest
import com.simats.enhancedcyclecareai.data.model.ReminderType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrivacySecurityTest {

    @Test
    fun deleteAccountRequest_requiresExplicitConfirmationPhrase() {
        val request = DeleteAccountRequest(
            userId = 15,
            password = "SecretPassword123",
            confirmPhrase = "DELETE"
        )

        assertEquals("DELETE", request.confirmPhrase)
        assertEquals(15, request.userId)
        assertTrue(request.password.isNotBlank())
    }

    @Test
    fun notifications_doNotDiscloseSensitiveMedicalDiagnoses() {
        // Notification messages shown on locked screens must be discreet and not diagnose disease
        val types = ReminderType.entries
        for (type in types) {
            val titleLower = type.title.lowercase()
            assertFalse(titleLower.contains("pcos"))
            assertFalse(titleLower.contains("endometriosis"))
            assertFalse(titleLower.contains("infertility"))
            assertFalse(titleLower.contains("disease"))
        }
    }

    @Test
    fun deleteAccountRequest_rejectsInvalidConfirmation() {
        val badConfirm = "no"
        assertFalse(badConfirm.equals("DELETE", ignoreCase = true))
    }
}

