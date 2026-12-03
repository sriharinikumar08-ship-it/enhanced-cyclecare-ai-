package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.data.model.ProfileData
import com.simats.enhancedcyclecareai.data.model.UpdateProfileDetailsRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileModuleTest {

    @Test
    fun profileData_holdsAllHealthAndDietaryFields() {
        val profile = ProfileData(
            id = 42,
            fullName = "Sarah Connor",
            email = "sarah@example.com",
            profileImage = "uploads/profiles/test.jpg",
            age = "26 years",
            cycleLength = "29 days",
            periodLength = "5 days",
            mostRecentPeriod = "2026-10-15",
            dietaryPreference = "Vegetarian",
            foodAllergies = "Peanuts",
            foodRestrictions = "No eggs",
            preferredMealStyle = "Indian · Home-style",
            eatingStyle = "Vegetarian",
            dislikedFoods = "Mushrooms",
            prepTime = "15–30 minutes"
        )

        assertEquals(42, profile.id)
        assertEquals("Sarah Connor", profile.fullName)
        assertEquals("26 years", profile.age)
        assertEquals("29 days", profile.cycleLength)
        assertEquals("Peanuts", profile.foodAllergies)
        assertEquals("Vegetarian", profile.dietaryPreference)
    }

    @Test
    fun updateProfileRequest_scopedToValidUserId() {
        val req = UpdateProfileDetailsRequest(
            userId = 12,
            fullName = "Ananya Rao",
            age = "24 years",
            cycleLength = "30 days"
        )

        assertTrue(req.userId > 0)
        assertEquals(12, req.userId)
        assertEquals("Ananya Rao", req.fullName)
        assertEquals("24 years", req.age)
    }

    @Test
    fun profileData_handlesNullableOptionalFields() {
        val minimalProfile = ProfileData(
            id = 5,
            fullName = "Test User",
            email = "user@test.com",
            profileImage = null
        )

        assertNotNull(minimalProfile.fullName)
        assertEquals(null, minimalProfile.profileImage)
        assertEquals(null, minimalProfile.age)
        assertEquals(null, minimalProfile.previousPcosDiagnosis)
    }

    @Test
    fun previousPcosDiagnosis_supportsAllFourOptionsAndSkipping() {
        val options = listOf(
            "Yes, diagnosed by a healthcare professional.",
            "No, not diagnosed.",
            "I'm unsure.",
            "Prefer not to disclose."
        )

        // 1. Verify all 4 options can be assigned to ProfileData and UpdateProfileDetailsRequest
        options.forEach { option ->
            val profile = ProfileData(
                id = 10,
                fullName = "Patient Name",
                email = "patient@test.com",
                profileImage = null,
                previousPcosDiagnosis = option
            )
            assertEquals(option, profile.previousPcosDiagnosis)

            val request = UpdateProfileDetailsRequest(
                userId = 10,
                previousPcosDiagnosis = option
            )
            assertEquals(option, request.previousPcosDiagnosis)
        }

        // 2. Verify skipping (null / omitted)
        val skippedProfile = ProfileData(
            id = 10,
            fullName = "Patient Name",
            email = "patient@test.com",
            profileImage = null,
            previousPcosDiagnosis = null
        )
        assertEquals(null, skippedProfile.previousPcosDiagnosis)

        val skippedRequest = UpdateProfileDetailsRequest(
            userId = 10,
            previousPcosDiagnosis = null
        )
        assertEquals(null, skippedRequest.previousPcosDiagnosis)
    }

    @Test
    fun profileFetchResponse_deserializesPreviousPcosDiagnosisFromJson() {
        val gson = com.google.gson.Gson()
        val json = """
            {
                "success": true,
                "message": "Profile fetched successfully",
                "profile": {
                    "id": 4,
                    "full_name": "shalini",
                    "email": "shalini456@gmail.com",
                    "profile_image": null,
                    "age": "24 years",
                    "cycle_length": "32 days",
                    "period_length": "5 days",
                    "most_recent_period": "05 Oct 2026",
                    "dietary_preference": "Vegetarian",
                    "food_allergies": "Peanuts",
                    "food_restrictions": "No eggs",
                    "preferred_meal_style": "Indian · Home-style · Quick meals",
                    "eating_style": "Vegetarian",
                    "disliked_foods": "Mushrooms",
                    "prep_time": "15–30 minutes",
                    "previous_pcos_diagnosis": "Yes, diagnosed by a healthcare professional."
                }
            }
        """.trimIndent()

        val response = gson.fromJson(json, com.simats.enhancedcyclecareai.data.model.ProfileFetchResponse::class.java)
        assertTrue(response.success)
        assertNotNull(response.profile)
        assertEquals("Yes, diagnosed by a healthcare professional.", response.profile?.previousPcosDiagnosis)
        assertEquals("shalini", response.profile?.fullName)
    }

    @Test
    fun updateProfileRequest_serializesPreviousPcosDiagnosisToJson() {
        val gson = com.google.gson.GsonBuilder().disableHtmlEscaping().create()
        val request = UpdateProfileDetailsRequest(
            userId = 4,
            age = "24 years",
            cycleLength = "32 days",
            previousPcosDiagnosis = "I'm unsure."
        )

        val json = gson.toJson(request)
        assertTrue(json.contains("\"user_id\":4"))
        assertTrue(json.contains("\"previous_pcos_diagnosis\":\"I'm unsure.\""))
    }
}

