package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.ui.screens.tracking.lifestyle.LifestyleTrackingViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class LifestyleDateTrackingTest {

    private lateinit var viewModel: LifestyleTrackingViewModel

    @Before
    fun setUp() {
        viewModel = LifestyleTrackingViewModel()
    }

    @Test
    fun normalizeLifestyleDateKey_formatsCorrectly() {
        // Today with suffix
        assertEquals("2026-11-23", SessionManager.normalizeLifestyleDateKey("23 Nov 2026 · Today"))

        // Standard display format
        assertEquals("2026-11-22", SessionManager.normalizeLifestyleDateKey("22 Nov 2026"))
        assertEquals("2026-10-16", SessionManager.normalizeLifestyleDateKey("16 Oct 2026"))

        // Single digit day
        assertEquals("2026-11-05", SessionManager.normalizeLifestyleDateKey("5 Nov 2026"))

        // ISO format (hyphenated date should not be broken by split)
        assertEquals("2026-10-16", SessionManager.normalizeLifestyleDateKey("2026-10-16"))

        // Slashed dates
        assertEquals("2026-10-16", SessionManager.normalizeLifestyleDateKey("16/10/2026"))
    }

    @Test
    fun normalizeLifestyleDateKey_distinctDatesProduceDistinctKeys() {
        val keyToday = SessionManager.normalizeLifestyleDateKey("23 Nov 2026 · Today")
        val keyYesterday = SessionManager.normalizeLifestyleDateKey("22 Nov 2026")
        val keyOctober = SessionManager.normalizeLifestyleDateKey("16 Oct 2026")

        assertNotEquals(keyToday, keyYesterday)
        assertNotEquals(keyToday, keyOctober)
        assertNotEquals(keyYesterday, keyOctober)

        assertEquals("2026-11-23", keyToday)
        assertEquals("2026-11-22", keyYesterday)
        assertEquals("2026-10-16", keyOctober)
    }

    @Test
    fun viewModel_initialDateIsToday() {
        val todayStr = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date())
        val currentDateText = viewModel.dateText.value

        assertTrue("Expected initial date to contain today's date formatted", currentDateText.contains(todayStr))
        assertTrue("Expected initial date to contain '· Today' suffix", currentDateText.contains("· Today"))
    }

    @Test
    fun viewModel_onDateChange_updatesDateText() {
        val pastDate = "16 Oct 2026"
        viewModel.onDateChange(pastDate)
        assertEquals("16 Oct 2026", viewModel.dateText.value)

        val yesterdayDate = "22 Nov 2026"
        viewModel.onDateChange(yesterdayDate)
        assertEquals("22 Nov 2026", viewModel.dateText.value)
    }

    @Test
    fun dateParsing_handlesBothPrefixedAndCleanDates() {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
        val testDateStr = "16 Oct 2026 · Today"
        val clean = if (testDateStr.contains("·")) testDateStr.substringBefore("·").trim() else testDateStr.trim()
        val parsed = sdf.parse(clean)

        val cal = Calendar.getInstance().apply { time = parsed!! }
        assertEquals(2026, cal.get(Calendar.YEAR))
        assertEquals(Calendar.OCTOBER, cal.get(Calendar.MONTH))
        assertEquals(16, cal.get(Calendar.DAY_OF_MONTH))
    }

    @Test
    fun dateKeys_sortDescendingCorrectly() {
        val keys = listOf("2026-10-10", "2026-11-23", "2026-10-15", "2026-11-01")
        val sorted = keys.sortedDescending()
        assertEquals(listOf("2026-11-23", "2026-11-01", "2026-10-15", "2026-10-10"), sorted)
    }
}
