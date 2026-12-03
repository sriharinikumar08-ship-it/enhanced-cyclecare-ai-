package com.simats.enhancedcyclecareai

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.ui.screens.tracking.lifestyle.LifestyleTrackingViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LifestyleDateTrackingInstrumentedTest {

    private lateinit var session: SessionManager

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        session = SessionManager.getInstance(context)
    }

    @Test
    fun testDateKeyNormalization() {
        // Today with suffix
        assertEquals("2026-11-23", SessionManager.normalizeLifestyleDateKey("23 Nov 2026 · Today"))
        // Past dates
        assertEquals("2026-10-16", SessionManager.normalizeLifestyleDateKey("16 Oct 2026"))
        assertEquals("2026-11-22", SessionManager.normalizeLifestyleDateKey("22 Nov 2026"))
        // ISO format
        assertEquals("2026-10-16", SessionManager.normalizeLifestyleDateKey("2026-10-16"))
    }

    @Test
    fun testSaveAndRetrieveDistinctDateLifestyleEntries() {
        val dateA = "16 Oct 2026"
        val dateB = "23 Nov 2026 · Today"

        // 1. Save Date A entry
        session.saveLifestyleDetails(
            sleepHours = 8,
            stressLevel = 2,
            activity = "Yoga",
            activeMinutes = "30 minutes",
            hydration = 7,
            observations = "Feeling relaxed",
            date = dateA
        )

        // 2. Verify Date A exists and matches saved values
        assertTrue(session.hasSavedLifestyleForDate(dateA))
        val recordA = session.getLifestyleForDate(dateA)
        assertNotNull(recordA)
        assertEquals(8, recordA!!.sleepHours)
        assertEquals(2, recordA.stressLevel)
        assertEquals("Yoga", recordA.activity)
        assertEquals("30 minutes", recordA.activeMinutes)
        assertEquals(7, recordA.hydration)
        assertEquals("Feeling relaxed", recordA.observations)

        // 3. Verify an unrecorded date returns null (no duplicate / no bleed)
        val unrecordedDate = "17 Oct 2026"
        assertFalse(session.hasSavedLifestyleForDate(unrecordedDate))
        assertNull(session.getLifestyleForDate(unrecordedDate))

        // 4. Save Date B entry
        session.saveLifestyleDetails(
            sleepHours = 6,
            stressLevel = 4,
            activity = "Running",
            activeMinutes = "45 minutes",
            hydration = 9,
            observations = "High stress before presentation",
            date = dateB
        )

        // 5. Verify Date B saved accurately
        val recordB = session.getLifestyleForDate(dateB)
        assertNotNull(recordB)
        assertEquals(6, recordB!!.sleepHours)
        assertEquals(4, recordB.stressLevel)
        assertEquals("Running", recordB.activity)
        assertEquals(9, recordB.hydration)

        // 6. Verify Date A remains untouched and uncorrupted
        val refreshedA = session.getLifestyleForDate(dateA)
        assertNotNull(refreshedA)
        assertEquals(8, refreshedA!!.sleepHours)
        assertEquals(2, refreshedA.stressLevel)
        assertEquals("Yoga", refreshedA.activity)
    }

    @Test
    fun testUpdateExistingDateEntryDoesNotCreateDuplicates() {
        val date = "15 Oct 2026"

        // Initial save
        session.saveLifestyleDetails(
            sleepHours = 7,
            stressLevel = 3,
            activity = "Walking",
            activeMinutes = "20 minutes",
            hydration = 6,
            observations = "Initial notes",
            date = date
        )

        val first = session.getLifestyleForDate(date)
        assertEquals(7, first?.sleepHours)
        assertEquals("Initial notes", first?.observations)

        // Update the entry on the same date
        session.saveLifestyleDetails(
            sleepHours = 9,
            stressLevel = 1,
            activity = "Swimming",
            activeMinutes = "40 minutes",
            hydration = 8,
            observations = "Updated relaxed day notes",
            date = date
        )

        val updated = session.getLifestyleForDate(date)
        assertNotNull(updated)
        assertEquals(9, updated!!.sleepHours)
        assertEquals(1, updated.stressLevel)
        assertEquals("Swimming", updated.activity)
        assertEquals("Updated relaxed day notes", updated.observations)
    }

    @Test
    fun testViewModelDateSelectionRestoresSavedEntryOrFreshBaseline() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val viewModel = LifestyleTrackingViewModel()

        val pastDate = "14 Oct 2026"
        // Seed saved entry for pastDate
        session.saveLifestyleDetails(
            sleepHours = 8,
            stressLevel = 1,
            activity = "Pilates",
            activeMinutes = "35 minutes",
            hydration = 8,
            observations = "Good energy today",
            date = pastDate
        )

        // User selects past date -> loads saved entry
        viewModel.onDateSelected(context, pastDate)
        assertEquals(pastDate, viewModel.dateText.value)
        assertEquals(8, viewModel.sleepHours.value)
        assertEquals(1, viewModel.stressLevel.value)
        assertEquals("Pilates", viewModel.selectedActivity.value)
        assertEquals("35 minutes", viewModel.activeMinutes.value)
        assertEquals(8, viewModel.hydrationGlasses.value)
        assertEquals("Good energy today", viewModel.otherObservations.value)

        // User selects a new, unrecorded date -> restores fresh baseline
        val newDate = "10 Oct 2026"
        viewModel.onDateSelected(context, newDate)
        assertEquals(newDate, viewModel.dateText.value)
        assertEquals(7, viewModel.sleepHours.value)
        assertEquals(3, viewModel.stressLevel.value)
        assertEquals("Walking", viewModel.selectedActivity.value)
        assertEquals("25 minutes", viewModel.activeMinutes.value)
        assertEquals(6, viewModel.hydrationGlasses.value)
        assertEquals("", viewModel.otherObservations.value)
    }

    @Test
    fun testGetAllLifestyleRecordsAndDeletion() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val viewModel = LifestyleTrackingViewModel()

        val date1 = "10 Oct 2026"
        val date2 = "12 Oct 2026"
        val date3 = "15 Oct 2026"

        session.saveLifestyleDetails(sleepHours = 6, stressLevel = 3, activity = "Walking", activeMinutes = "20m", hydration = 6, observations = "Note 10", date = date1)
        session.saveLifestyleDetails(sleepHours = 7, stressLevel = 2, activity = "Yoga", activeMinutes = "30m", hydration = 7, observations = "Note 12", date = date2)
        session.saveLifestyleDetails(sleepHours = 8, stressLevel = 1, activity = "Running", activeMinutes = "45m", hydration = 8, observations = "Note 15", date = date3)

        // Verify all records retrieved in descending date order
        val allRecords = session.getAllLifestyleRecords()
        assertTrue(allRecords.size >= 3)
        val dateKeys = allRecords.map { SessionManager.normalizeLifestyleDateKey(it.date) }
        assertTrue(dateKeys.contains("2026-10-10"))
        assertTrue(dateKeys.contains("2026-10-12"))
        assertTrue(dateKeys.contains("2026-10-15"))

        // Ensure 15th appears before 12th, and 12th appears before 10th
        val idx15 = dateKeys.indexOf("2026-10-15")
        val idx12 = dateKeys.indexOf("2026-10-12")
        val idx10 = dateKeys.indexOf("2026-10-10")
        assertTrue(idx15 < idx12)
        assertTrue(idx12 < idx10)

        // Test ViewModel loadHistory
        viewModel.loadHistory(context)
        val vmRecords = viewModel.historyRecords.value
        assertTrue(vmRecords.any { SessionManager.normalizeLifestyleDateKey(it.date) == "2026-10-12" && it.activity == "Yoga" })

        // Test Edit Record
        val recordToEdit = vmRecords.first { SessionManager.normalizeLifestyleDateKey(it.date) == "2026-10-12" }
        viewModel.editRecord(context, recordToEdit)
        assertEquals(recordToEdit.date, viewModel.dateText.value)
        assertEquals(7, viewModel.sleepHours.value)
        assertEquals("Yoga", viewModel.selectedActivity.value)

        // Test Delete Record
        viewModel.deleteRecord(context, recordToEdit)
        assertFalse(session.hasSavedLifestyleForDate(date2))
        assertNull(session.getLifestyleForDate(date2))
        val afterDeleteRecords = viewModel.historyRecords.value
        assertFalse(afterDeleteRecords.any { SessionManager.normalizeLifestyleDateKey(it.date) == "2026-10-12" })
        // Remaining records intact
        assertTrue(session.hasSavedLifestyleForDate(date1))
        assertTrue(session.hasSavedLifestyleForDate(date3))

        // Cleanup
        session.deleteLifestyleRecord(date1)
        session.deleteLifestyleRecord(date3)
    }
}
