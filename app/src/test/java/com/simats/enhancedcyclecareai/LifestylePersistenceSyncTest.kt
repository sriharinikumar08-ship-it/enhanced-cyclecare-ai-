package com.simats.enhancedcyclecareai

import com.google.gson.Gson
import com.simats.enhancedcyclecareai.data.api.ApiService
import com.simats.enhancedcyclecareai.data.model.LifestyleActionResponse
import com.simats.enhancedcyclecareai.data.model.LifestyleAddRequest
import com.simats.enhancedcyclecareai.data.model.LifestyleApiRecord
import com.simats.enhancedcyclecareai.data.model.LifestyleDeleteRequest
import com.simats.enhancedcyclecareai.data.model.LifestyleHistoryResponse
import com.simats.enhancedcyclecareai.data.repository.LifestyleRepository
import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.ui.screens.tracking.lifestyle.LifestyleTrackingViewModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class LifestylePersistenceSyncTest {

    @Test
    fun lifestyleApiRecord_mapsToSyncedSessionRecordCorrectly() {
        val apiRecord = LifestyleApiRecord(
            id = 42,
            userId = 17,
            recordDate = "2026-11-30",
            sleepHours = 8,
            stressLevel = 2,
            activity = "Walking",
            activeMinutes = "30 minutes",
            hydrationGlasses = 7,
            observations = "Evening walk helped relax",
            createdAt = "2026-11-30 20:10:00",
            updatedAt = "2026-11-30 20:10:00"
        )
        val mapped = LifestyleRepository.toSessionRecord(apiRecord)
        assertEquals(42, mapped.backendId)
        assertTrue(mapped.isSynced)
        assertEquals("server_42", mapped.id)
        assertEquals("30 Nov 2026", mapped.date)
        assertEquals(8, mapped.sleepHours)
        assertEquals(2, mapped.stressLevel)
        assertEquals("Walking", mapped.activity)
        assertEquals("30 minutes", mapped.activeMinutes)
        assertEquals(7, mapped.hydration)
        assertEquals("Evening walk helped relax", mapped.observations)
    }

    @Test
    fun lifestyleModels_serializeExpectedPhpJsonKeys() {
        val gson = Gson()
        val req = LifestyleAddRequest(
            id = null,
            userId = 17,
            recordDate = "2026-11-30",
            sleepHours = 7,
            stressLevel = 3,
            activity = "Yoga",
            activeMinutes = "20 minutes",
            hydrationGlasses = 6,
            observations = "Feeling calm",
            clientRequestId = "req_123"
        )
        val json = gson.toJson(req)
        assertTrue(json.contains("\"user_id\":17"))
        assertTrue(json.contains("\"record_date\":\"2026-11-30\""))
        assertTrue(json.contains("\"sleep_hours\":7"))
        assertTrue(json.contains("\"stress_level\":3"))
        assertTrue(json.contains("\"active_minutes\":\"20 minutes\""))
        assertTrue(json.contains("\"hydration_glasses\":6"))
        assertTrue(json.contains("\"client_request_id\":\"req_123\""))
    }

    @Test
    fun normalizeLifestyleDateKey_handlesTodaySuffixAndDisplayFormats() {
        assertEquals("2026-11-30", SessionManager.normalizeLifestyleDateKey("30 Nov 2026 · Today"))
        assertEquals("2026-11-29", SessionManager.normalizeLifestyleDateKey("29 Nov 2026"))
        assertEquals("2026-11-28", SessionManager.normalizeLifestyleDateKey("2026-11-28"))
    }

    @Test
    fun lifestyleRepository_handlesSuccessFailureAndDeleteProperly() = runBlocking {
        val fakeApi = java.lang.reflect.Proxy.newProxyInstance(
            ApiService::class.java.classLoader,
            arrayOf(ApiService::class.java)
        ) { _, method, args ->
            when (method.name) {
                "saveLifestyleRecord" -> {
                    val body = args[0] as LifestyleAddRequest
                    if (body.userId <= 0) {
                        LifestyleActionResponse(false, "Valid user_id is required", null)
                    } else {
                        LifestyleActionResponse(
                            success = true,
                            message = "Lifestyle logged successfully",
                            data = LifestyleApiRecord(
                                id = body.id ?: 101,
                                userId = body.userId,
                                recordDate = body.recordDate,
                                sleepHours = body.sleepHours,
                                stressLevel = body.stressLevel,
                                activity = body.activity,
                                activeMinutes = body.activeMinutes,
                                hydrationGlasses = body.hydrationGlasses,
                                observations = body.observations
                            )
                        )
                    }
                }
                "getLifestyleHistory" -> {
                    val uid = args[0] as Int
                    if (uid == 999) {
                        LifestyleHistoryResponse(true, "Empty", emptyList())
                    } else {
                        LifestyleHistoryResponse(
                            true,
                            "OK",
                            listOf(
                                LifestyleApiRecord(101, uid, "2026-11-30", 8, 1, "Yoga", "30 minutes", 8, "Note")
                            )
                        )
                    }
                }
                "deleteLifestyleRecord" -> {
                    val req = args[0] as LifestyleDeleteRequest
                    if (req.id == 101 && req.userId == 17) {
                        LifestyleActionResponse(true, "Deleted", null)
                    } else {
                        LifestyleActionResponse(false, "Lifestyle record not found or does not belong to this user", null)
                    }
                }
                else -> throw IOException("Unexpected call: ${method.name}")
            }
        } as ApiService

        val repo = LifestyleRepository(apiService = fakeApi)

        val saveOk = repo.saveLifestyleRecord(
            userId = 17,
            recordDate = "30 Nov 2026 · Today",
            sleepHours = 8,
            stressLevel = 1,
            activity = "Yoga",
            activeMinutes = "30 minutes",
            hydrationGlasses = 8,
            observations = "Note",
            clientRequestId = "abc"
        )
        assertTrue(saveOk.isSuccess)
        assertEquals(101, saveOk.getOrNull()?.data?.id)

        val emptyHist = repo.getLifestyleHistory(999)
        assertTrue(emptyHist.isSuccess)
        assertTrue(emptyHist.getOrNull().orEmpty().isEmpty())

        val userHist = repo.getLifestyleHistory(17)
        assertTrue(userHist.isSuccess)
        assertEquals(1, userHist.getOrNull()?.size)

        val wrongOwnerDelete = repo.deleteLifestyleRecord(101, 4)
        assertTrue(wrongOwnerDelete.isFailure)

        val rightOwnerDelete = repo.deleteLifestyleRecord(101, 17)
        assertTrue(rightOwnerDelete.isSuccess)
    }

    @Test
    fun lifestyleTrackingViewModel_exposesCleanSyncStates() {
        val vm = LifestyleTrackingViewModel()
        assertFalse(vm.isSaving.value)
        assertNull(vm.historyError.value)
        assertNull(vm.saveError.value)
        assertEquals(0, vm.editingBackendId.value)
    }
}
