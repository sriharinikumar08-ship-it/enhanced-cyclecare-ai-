package com.simats.enhancedcyclecareai

import com.simats.enhancedcyclecareai.data.model.CycleDeleteRequest
import com.simats.enhancedcyclecareai.data.model.CycleDeleteResponse
import com.simats.enhancedcyclecareai.data.model.CycleRecord
import com.simats.enhancedcyclecareai.data.repository.CycleRepository
import com.simats.enhancedcyclecareai.ui.screens.tracking.cycle.CycleDetailsViewModel
import com.simats.enhancedcyclecareai.ui.screens.tracking.cycle.HistoryItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CycleAnalyticsTest {

    @Test
    fun testHistoryItemContainsRecordIdAndYearInDates() {
        val testItem = HistoryItem(
            id = 4,
            dateRange = "23 Mar → 23 Sep",
            fullDateRangeWithYear = "23 Mar 2027 – 23 Sep 2027",
            periodInfo = "Period duration: 185 days",
            durationTag = "185 days",
            startDate = "2027-03-23",
            endDate = "2027-09-23",
            flow = "Medium",
            pain = "Mild",
            notes = "Test cycle"
        )

        assertEquals(4, testItem.id)
        assertTrue("fullDateRangeWithYear must include the year 2027", testItem.fullDateRangeWithYear.contains("2027"))
        assertTrue("fullDateRangeWithYear must include start and end", testItem.fullDateRangeWithYear.contains("23 Mar 2027") && testItem.fullDateRangeWithYear.contains("23 Sep 2027"))
        assertFalse("durationTag must not be static '--'", testItem.durationTag == "--")
    }

    @Test
    fun testDeleteDialogSelectionAndDismissal() {
        val viewModel = CycleDetailsViewModel()

        val item = HistoryItem(
            id = 4,
            dateRange = "23 Mar → 23 Sep",
            fullDateRangeWithYear = "23 Mar 2027 – 23 Sep 2027",
            periodInfo = "Period duration: 185 days",
            durationTag = "185 days",
            startDate = "2027-03-23",
            endDate = "2027-09-23"
        )

        assertNull(viewModel.selectedRecordForDelete.value)

        viewModel.onDeleteRecordClicked(item)
        assertNotNull(viewModel.selectedRecordForDelete.value)
        assertEquals(4, viewModel.selectedRecordForDelete.value?.id)
        assertEquals("23 Mar 2027 – 23 Sep 2027", viewModel.selectedRecordForDelete.value?.fullDateRangeWithYear)

        viewModel.onDismissDeleteDialog()
        assertNull(viewModel.selectedRecordForDelete.value)
    }

    @Test
    fun testViewDetailsDialogSelectionAndDismissal() {
        val viewModel = CycleDetailsViewModel()

        val item = HistoryItem(
            id = 5,
            dateRange = "15 Oct → 23 Nov",
            fullDateRangeWithYear = "15 Oct 2027 – 23 Nov 2027",
            periodInfo = "Period duration: 40 days",
            durationTag = "40 days",
            startDate = "2027-10-15",
            endDate = "2027-11-23"
        )

        assertNull(viewModel.selectedRecordForDetails.value)

        viewModel.onViewRecordDetails(item)
        assertNotNull(viewModel.selectedRecordForDetails.value)
        assertEquals(5, viewModel.selectedRecordForDetails.value?.id)

        viewModel.onDismissRecordDetails()
        assertNull(viewModel.selectedRecordForDetails.value)
    }

    @Test
    fun testFullHistoryViewAllToggle() {
        val viewModel = CycleDetailsViewModel()

        assertFalse(viewModel.showFullHistory.value)

        viewModel.onViewAllClicked()
        assertTrue(viewModel.showFullHistory.value)

        viewModel.onDismissFullHistory()
        assertFalse(viewModel.showFullHistory.value)
    }

    @Test
    fun testCycleDeleteModelSerialization() {
        val request = CycleDeleteRequest(userId = 17, id = 4)
        assertEquals(17, request.userId)
        assertEquals(4, request.id)

        val response = CycleDeleteResponse(success = true, message = "Cycle record deleted successfully")
        assertTrue(response.success)
        assertEquals("Cycle record deleted successfully", response.message)
    }
}
