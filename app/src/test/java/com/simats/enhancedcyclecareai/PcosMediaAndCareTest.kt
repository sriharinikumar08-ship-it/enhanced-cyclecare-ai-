package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.domain.guidance.ExerciseCategoryKey
import com.simats.enhancedcyclecareai.domain.guidance.PcosExerciseCatalog
import com.simats.enhancedcyclecareai.domain.media.MediaCatalog
import com.simats.enhancedcyclecareai.domain.nutrition.CuisineMealCatalog
import com.simats.enhancedcyclecareai.domain.nutrition.PcosNutritionCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class PcosMediaAndCareTest {

    @Test
    fun everyPcosExerciseHasVerifiedPhotoMetadataAndBeginnerGuidance() {
        val exercises = PcosExerciseCatalog.allPcosExercises
        assertTrue(exercises.isNotEmpty())

        exercises.forEach { ex ->
            assertFalse("PCOS routine should avoid intense gym squats: ${ex.id}", ex.titleEn.contains("squat", ignoreCase = true))
            assertFalse("PCOS routine should avoid gym push-ups: ${ex.id}", ex.titleEn.contains("push-up", ignoreCase = true))
            val asset = ex.resolvedMediaAsset()
            assertNotEquals("Missing photo for ${ex.id}", 0, asset.photoRes)
            assertTrue("Missing attribution for ${ex.id}", asset.attributionText.isNotBlank())
            if (ex.category == ExerciseCategoryKey.WALKING_AEROBIC) {
                assertFalse("Walking exercises must not attach instructional videos: ${ex.id}", asset.hasEmbeddedVideo)
                assertTrue("Walking exercises must not attach YouTube video queries: ${ex.id}", asset.externalVideoQuery.isBlank())
            } else {
                assertTrue(
                    "Missing external search query for ${ex.id}",
                    asset.buildExternalYouTubeSearchUrl().startsWith("https://www.youtube.com/results?search_query=")
                )
                assertTrue(
                    "Embedded video must map to verified raw .webm or https url for ${ex.id}",
                    asset.videoRawRes != null || asset.videoStreamUrl?.startsWith("https://") == true
                )
                assertTrue("Non-walking exercise must provide an embedded video demo: ${ex.id}", asset.hasEmbeddedVideo)
            }
            assertTrue(ex.displayStartingPosition("en").isNotBlank())
            assertTrue(ex.displayBreathingCue("en").isNotBlank())
            assertTrue(ex.displayCommonMistakes("en").isNotBlank())
            assertTrue(ex.displayEasierMod("en").isNotBlank())
            assertTrue(ex.displayHarderVar("en").isNotBlank())
            assertTrue(ex.displayStartingPosition("ta").isNotBlank())
            assertTrue(ex.setsCount >= 1)
            assertTrue(ex.restSeconds > 0)
        }
    }

    @Test
    fun weeklyExercisePlanHasSevenVariedDaysIncludingRestDays() {
        val plan = PcosExerciseCatalog.buildWeeklyPlan()
        assertEquals(7, plan.size)
        assertEquals((1..7).toList(), plan.map { it.dayNumber })

        val restDays = plan.filter { it.isRestDay }
        assertTrue("Expected scheduled rest days in weekly plan", restDays.size >= 2)
        restDays.forEach { day ->
            assertTrue(day.displayRestNote("en").isNotBlank())
            assertTrue(day.displayRestNote("ta").isNotBlank())
        }

        plan.forEach { day ->
            assertEquals("Day ${day.dayNumber} must suggest exactly 2 daily exercises", 2, day.exerciseIds.size)
            day.exerciseIds.forEach { exId ->
                assertNotNull("Unknown exerciseId $exId in Day ${day.dayNumber}", PcosExerciseCatalog.findById(exId))
            }
        }

        assertEquals(1, PcosExerciseCatalog.resolveTodayDayNumber(Calendar.MONDAY))
        assertEquals(7, PcosExerciseCatalog.resolveTodayDayNumber(Calendar.SUNDAY))
    }

    @Test
    fun everyPcosRecipeResolvesToDishMatchedPhotoAndAttribution() {
        val recipes = PcosNutritionCatalog.allPcosRecipes
        assertTrue(recipes.isNotEmpty())

        recipes.forEach { recipe ->
            val asset = recipe.resolvedMediaAsset()
            assertNotEquals("Missing photo for ${recipe.mealKey}", 0, asset.photoRes)
            assertTrue("Missing attribution for ${recipe.mealKey}", asset.attributionText.isNotBlank())
            assertFalse("Should use real photo not vector placeholder", asset.photoRes == R.drawable.ic_food_generic_meal)
        }
    }

    @Test
    fun dishMatchedPhotosMatchSpecificIndianAndTamilDishes() {
        assertEquals(R.drawable.photo_food_idli_sambar, CuisineMealCatalog.getFoodPhotoRes("Ragi Vegetable Idli with Drumstick Sambar"))
        assertEquals(R.drawable.photo_food_pesarattu, CuisineMealCatalog.getFoodPhotoRes("Green Moong Pesarattu"))
        assertEquals(R.drawable.photo_food_pongal, CuisineMealCatalog.getFoodPhotoRes("Thinai (Foxtail Millet) Pongal"))
        assertEquals(R.drawable.photo_food_fish_curry, CuisineMealCatalog.getFoodPhotoRes("Tamil Meen Kuzhambu (Fish Curry)"))
        assertEquals(R.drawable.photo_food_chicken_curry, CuisineMealCatalog.getFoodPhotoRes("Curry-Leaf Pepper Chicken"))
        assertEquals(R.drawable.photo_food_egg_bhurji, CuisineMealCatalog.getFoodPhotoRes("Spinach Egg Bhurji"))
        assertEquals(R.drawable.photo_food_paneer_bhurji, CuisineMealCatalog.getFoodPhotoRes("Spiced Paneer Bhurji"))
        assertEquals(R.drawable.photo_food_makhana, CuisineMealCatalog.getFoodPhotoRes("Roasted Makhana"))
        assertEquals(R.drawable.photo_food_chaas, CuisineMealCatalog.getFoodPhotoRes("Neer Mor (Spiced Buttermilk)"))
        assertEquals(R.drawable.photo_food_guava, CuisineMealCatalog.getFoodPhotoRes("Fresh Guava Slices"))
        assertEquals(R.drawable.photo_food_sweet_potato, CuisineMealCatalog.getFoodPhotoRes("Steamed Sweet Potato Chaat"))
    }
}
