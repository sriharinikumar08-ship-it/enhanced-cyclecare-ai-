package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.data.model.SymptomRecord
import com.simats.enhancedcyclecareai.ui.screens.tracking.symptoms.SymptomTrackingViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SymptomTrackingStateTest {

    private lateinit var viewModel: SymptomTrackingViewModel

    @Before
    fun setUp() {
        viewModel = SymptomTrackingViewModel()
    }

    @Test
    fun testCase1_initialSingleSymptom() {
        val selected = viewModel.selectedSymptoms.value
        assertEquals(1, selected.size)
        assertTrue(selected.contains("Fatigue"))

        val entries = viewModel.symptomEntries.value
        assertNotNull(entries["Fatigue"])
        assertEquals(3f, entries["Fatigue"]?.severityLevel)
    }

    @Test
    fun testCase2_twoSymptomsIndependentInformation() {
        // Select Cramps as well
        viewModel.toggleSymptom("Cramps")
        val selected = viewModel.selectedSymptoms.value
        assertEquals(2, selected.size)
        assertTrue(selected.contains("Fatigue"))
        assertTrue(selected.contains("Cramps"))

        // Set different severity, duration, and notes for each
        viewModel.onSymptomSeverityChange("Fatigue", 4f)
        viewModel.onSymptomDurationChange("Fatigue", "1 hour")
        viewModel.onSymptomNotesChange("Fatigue", "Afternoon dip")

        viewModel.onSymptomSeverityChange("Cramps", 8f)
        viewModel.onSymptomDurationChange("Cramps", "4 hours")
        viewModel.onSymptomNotesChange("Cramps", "Lower abdomen cramps")

        val entries = viewModel.symptomEntries.value
        assertEquals(4f, entries["Fatigue"]?.severityLevel)
        assertEquals("1 hour", entries["Fatigue"]?.durationText)
        assertEquals("Afternoon dip", entries["Fatigue"]?.notesText)

        assertEquals(8f, entries["Cramps"]?.severityLevel)
        assertEquals("4 hours", entries["Cramps"]?.durationText)
        assertEquals("Lower abdomen cramps", entries["Cramps"]?.notesText)
    }

    @Test
    fun testCase3_threeSymptomsDistinctInformation() {
        viewModel.toggleSymptom("Cramps")
        viewModel.toggleSymptom("Headache")

        viewModel.onSymptomSeverityChange("Fatigue", 2f)
        viewModel.onSymptomDurationChange("Fatigue", "30 mins")
        viewModel.onSymptomNotesChange("Fatigue", "Slight tiredness")

        viewModel.onSymptomSeverityChange("Cramps", 7f)
        viewModel.onSymptomDurationChange("Cramps", "All day")
        viewModel.onSymptomNotesChange("Cramps", "Warm compress used")

        viewModel.onSymptomSeverityChange("Headache", 5f)
        viewModel.onSymptomDurationChange("Headache", "2 hours")
        viewModel.onSymptomNotesChange("Headache", "Tension headache")

        val entries = viewModel.symptomEntries.value
        assertEquals(2f, entries["Fatigue"]?.severityLevel)
        assertEquals(7f, entries["Cramps"]?.severityLevel)
        assertEquals(5f, entries["Headache"]?.severityLevel)

        assertEquals("30 mins", entries["Fatigue"]?.durationText)
        assertEquals("All day", entries["Cramps"]?.durationText)
        assertEquals("2 hours", entries["Headache"]?.durationText)
    }

    @Test
    fun testCase4_changeOneSymptomDoesNotAffectOthers() {
        viewModel.toggleSymptom("Cramps")
        viewModel.toggleSymptom("Headache")

        viewModel.onSymptomSeverityChange("Fatigue", 3f)
        viewModel.onSymptomSeverityChange("Cramps", 6f)
        viewModel.onSymptomSeverityChange("Headache", 4f)

        // Change Cramps severity to 9f
        viewModel.onSymptomSeverityChange("Cramps", 9f)

        val entries = viewModel.symptomEntries.value
        assertEquals(3f, entries["Fatigue"]?.severityLevel)
        assertEquals(9f, entries["Cramps"]?.severityLevel)
        assertEquals(4f, entries["Headache"]?.severityLevel)
    }

    @Test
    fun testCase5_deselectAndReselectPreservesInformation() {
        viewModel.toggleSymptom("Cramps")
        viewModel.onSymptomSeverityChange("Cramps", 8f)
        viewModel.onSymptomDurationChange("Cramps", "5 hours")
        viewModel.onSymptomNotesChange("Cramps", "Severe aching")

        // Deselect Cramps
        viewModel.toggleSymptom("Cramps")
        assertFalse(viewModel.selectedSymptoms.value.contains("Cramps"))

        // Re-select Cramps
        viewModel.toggleSymptom("Cramps")
        assertTrue(viewModel.selectedSymptoms.value.contains("Cramps"))

        val entries = viewModel.symptomEntries.value
        assertEquals(8f, entries["Cramps"]?.severityLevel)
        assertEquals("5 hours", entries["Cramps"]?.durationText)
        assertEquals("Severe aching", entries["Cramps"]?.notesText)
    }

    @Test
    fun testCase6_loadSavedRecordForEditing() {
        val savedRecord = SymptomRecord(
            id = 42,
            userId = 16,
            symptomName = "Headache",
            severity = "7 / 10 · Severe",
            symptomDate = "2026-11-17",
            notes = "Duration: 3 hours. Throbbing pain behind eyes",
            createdAt = "2026-11-17 10:00:00"
        )

        viewModel.loadSavedRecordForEditing(savedRecord)

        val selected = viewModel.selectedSymptoms.value
        assertEquals(1, selected.size)
        assertTrue(selected.contains("Headache"))

        val entry = viewModel.symptomEntries.value["Headache"]
        assertNotNull(entry)
        assertEquals(7f, entry?.severityLevel)
        assertEquals("3 hours", entry?.durationText)
        assertEquals("Throbbing pain behind eyes", entry?.notesText)
    }

    @Test
    fun testCase7_severityCategoryCalculation() {
        assertEquals("Mild", viewModel.getSeverityCategory(1f))
        assertEquals("Mild", viewModel.getSeverityCategory(3f))
        assertEquals("Moderate", viewModel.getSeverityCategory(4f))
        assertEquals("Moderate", viewModel.getSeverityCategory(6f))
        assertEquals("Severe", viewModel.getSeverityCategory(7f))
        assertEquals("Severe", viewModel.getSeverityCategory(10f))
    }
}
