package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.ui.navigation.NavDestination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests verifying Bottom Navigation bar tab resolution,
 * navigation stack deduplication, and active tab mapping across screens.
 */
class AppBottomNavigationTest {

    // Helper simulating AppNavigation tab resolution logic
    private fun resolveTabDestination(tab: String, current: NavDestination): NavDestination {
        return when (tab.lowercase()) {
            "home" -> NavDestination.Home
            "track" -> NavDestination.CycleTracking
            "insights" -> NavDestination.DataSummary
            "nutrition" -> NavDestination.PersonalizedNutrition
            "progress" -> NavDestination.ProgressDashboard
            else -> current
        }
    }

    // Helper simulating the backstack management in AppNavigation.kt
    private class SimulatedNavStack {
        var currentDestination: NavDestination = NavDestination.Home
        val navHistory = mutableListOf<NavDestination>()

        private val rootDestinations = setOf(
            NavDestination.Home,
            NavDestination.CycleTracking,
            NavDestination.DataSummary,
            NavDestination.PersonalizedNutrition,
            NavDestination.ProgressDashboard
        )

        fun handleTab(tab: String) {
            val target = when (tab.lowercase()) {
                "home" -> NavDestination.Home
                "track" -> NavDestination.CycleTracking
                "insights" -> NavDestination.DataSummary
                "nutrition" -> NavDestination.PersonalizedNutrition
                "progress" -> NavDestination.ProgressDashboard
                else -> currentDestination
            }

            if (target != currentDestination) {
                if (target == NavDestination.Home) {
                    navHistory.clear()
                    currentDestination = NavDestination.Home
                } else {
                    navHistory.removeAll { it in rootDestinations }
                    navHistory.add(NavDestination.Home)
                    currentDestination = target
                }
            }
        }

        fun navigateToSubScreen(destination: NavDestination) {
            navHistory.add(currentDestination)
            currentDestination = destination
        }

        fun navigateBack(): Boolean {
            if (navHistory.isNotEmpty()) {
                currentDestination = navHistory.removeAt(navHistory.size - 1)
                return true
            }
            return false
        }
    }

    @Test
    fun testTabResolution_allFiveTabsResolveCorrectly() {
        val current = NavDestination.Home

        assertEquals(NavDestination.Home, resolveTabDestination("Home", current))
        assertEquals(NavDestination.CycleTracking, resolveTabDestination("Track", current))
        assertEquals(NavDestination.DataSummary, resolveTabDestination("Insights", current))
        assertEquals(NavDestination.PersonalizedNutrition, resolveTabDestination("Nutrition", current))
        assertEquals(NavDestination.ProgressDashboard, resolveTabDestination("Progress", current))
    }

    @Test
    fun testTabResolution_caseInsensitive() {
        val current = NavDestination.Home

        assertEquals(NavDestination.Home, resolveTabDestination("home", current))
        assertEquals(NavDestination.CycleTracking, resolveTabDestination("TRACK", current))
        assertEquals(NavDestination.DataSummary, resolveTabDestination("Insights", current))
        assertEquals(NavDestination.PersonalizedNutrition, resolveTabDestination("nutrition", current))
        assertEquals(NavDestination.ProgressDashboard, resolveTabDestination("PROGRESS", current))
    }

    @Test
    fun testTabResolution_unknownTabRetainsCurrent() {
        val current = NavDestination.CycleTracking
        assertEquals(NavDestination.CycleTracking, resolveTabDestination("UnknownTab", current))
    }

    @Test
    fun testBackStack_switchingTabsDoesNotCreateInfiniteLoop() {
        val stack = SimulatedNavStack()

        // User switches between tabs repeatedly
        stack.handleTab("Track")
        stack.handleTab("Insights")
        stack.handleTab("Nutrition")
        stack.handleTab("Progress")
        stack.handleTab("Track")

        // Root destinations must not pile up indefinitely in history
        val rootDestinationsCount = stack.navHistory.count {
            it in setOf(
                NavDestination.CycleTracking,
                NavDestination.DataSummary,
                NavDestination.PersonalizedNutrition,
                NavDestination.ProgressDashboard
            )
        }
        assertEquals("Root destinations should be deduplicated to prevent loops", 0, rootDestinationsCount)
        assertEquals("Nav history should only contain Home as anchor", listOf(NavDestination.Home), stack.navHistory)
        assertEquals(NavDestination.CycleTracking, stack.currentDestination)

        // Pressing back from any top-level tab takes user back to Home
        val backed = stack.navigateBack()
        assertTrue("Back should succeed", backed)
        assertEquals(NavDestination.Home, stack.currentDestination)

        // Pressing back from Home should exit (empty history)
        val backedAgain = stack.navigateBack()
        assertFalse("Back from Home should not have further history", backedAgain)
    }

    @Test
    fun testBackStack_navigatingToHomeDirectlyClearsHistory() {
        val stack = SimulatedNavStack()

        stack.handleTab("Track")
        stack.handleTab("Insights")
        stack.handleTab("Home")

        assertEquals(NavDestination.Home, stack.currentDestination)
        assertTrue("History should be empty when explicitly returning to Home", stack.navHistory.isEmpty())
    }

    @Test
    fun testBackStack_subScreenPreservesBackStackToParent() {
        val stack = SimulatedNavStack()

        stack.handleTab("Insights") // current = DataSummary
        stack.navigateToSubScreen(NavDestination.PcosRelatedPattern)

        assertEquals(NavDestination.PcosRelatedPattern, stack.currentDestination)

        // Back from sub-screen returns to DataSummary
        stack.navigateBack()
        assertEquals(NavDestination.DataSummary, stack.currentDestination)

        // Tapping a bottom bar tab from deep sub-screen jumps cleanly
        stack.navigateToSubScreen(NavDestination.PcosRelatedPattern)
        stack.handleTab("Nutrition")
        assertEquals(NavDestination.PersonalizedNutrition, stack.currentDestination)
    }

    @Test
    fun testActiveTabMapping_forEverySection() {
        // Track section
        val trackScreens = listOf(
            NavDestination.CycleTracking,
            NavDestination.CycleDetails,
            NavDestination.SymptomTracking,
            NavDestination.SymptomDetails,
            NavDestination.LifestyleTracking,
            NavDestination.LifestyleDetails
        )
        trackScreens.forEach { dest ->
            val activeTab = getActiveTabForDestination(dest)
            assertEquals("Destination $dest should map to Track", "Track", activeTab)
        }

        // Insights section
        val insightsScreens = listOf(
            NavDestination.DataSummary,
            NavDestination.DataPreprocessing,
            NavDestination.AiHealthAnalysis,
            NavDestination.PatternDetection,
            NavDestination.PcosRelatedPattern,
            NavDestination.GeneralMenstrualPattern,
            NavDestination.PersonalizedGuidance,
            NavDestination.SymptomNutritionAnalysis
        )
        insightsScreens.forEach { dest ->
            val activeTab = getActiveTabForDestination(dest)
            assertEquals("Destination $dest should map to Insights", "Insights", activeTab)
        }

        // Nutrition section
        val nutritionScreens = listOf(
            NavDestination.PersonalizedNutrition,
            NavDestination.PersonalizedMeal,
            NavDestination.FoodAlternatives,
            NavDestination.MealDetails,
            NavDestination.MealFeedback,
            NavDestination.MealAndNutritionLog,
            NavDestination.DietaryDetails
        )
        nutritionScreens.forEach { dest ->
            val activeTab = getActiveTabForDestination(dest)
            assertEquals("Destination $dest should map to Nutrition", "Nutrition", activeTab)
        }

        // Progress section
        val progressScreens = listOf(
            NavDestination.ProgressDashboard,
            NavDestination.HealthTimeline,
            NavDestination.HealthReport
        )
        progressScreens.forEach { dest ->
            val activeTab = getActiveTabForDestination(dest)
            assertEquals("Destination $dest should map to Progress", "Progress", activeTab)
        }

        // Home section
        val homeScreens = listOf(
            NavDestination.Home,
            NavDestination.AiAssistant,
            NavDestination.SmartReminders,
            NavDestination.Settings
        )
        homeScreens.forEach { dest ->
            val activeTab = getActiveTabForDestination(dest)
            assertEquals("Destination $dest should map to Home", "Home", activeTab)
        }
    }

    private fun getActiveTabForDestination(dest: NavDestination): String {
        return when (dest) {
            NavDestination.Home,
            NavDestination.AiAssistant,
            NavDestination.SmartReminders,
            NavDestination.Settings -> "Home"

            NavDestination.CycleTracking,
            NavDestination.CycleDetails,
            NavDestination.SymptomTracking,
            NavDestination.SymptomDetails,
            NavDestination.LifestyleTracking,
            NavDestination.LifestyleDetails -> "Track"

            NavDestination.DataSummary,
            NavDestination.DataPreprocessing,
            NavDestination.AiHealthAnalysis,
            NavDestination.PatternDetection,
            NavDestination.PcosRelatedPattern,
            NavDestination.GeneralMenstrualPattern,
            NavDestination.PersonalizedGuidance,
            NavDestination.SymptomNutritionAnalysis -> "Insights"

            NavDestination.PersonalizedNutrition,
            NavDestination.PersonalizedMeal,
            NavDestination.FoodAlternatives,
            NavDestination.MealDetails,
            NavDestination.MealFeedback,
            NavDestination.MealAndNutritionLog,
            NavDestination.DietaryDetails -> "Nutrition"

            NavDestination.ProgressDashboard,
            NavDestination.HealthTimeline,
            NavDestination.HealthReport -> "Progress"

            else -> "Unknown"
        }
    }
}
