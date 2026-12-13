package com.example.smartparking

import com.example.smartparking.core.common.Resource
import com.example.smartparking.domain.model.GateDecision
import com.example.smartparking.domain.model.ParkingSession
import com.example.smartparking.domain.model.ParkingSlot
import com.example.smartparking.domain.repository.ParkingRepository
import com.example.smartparking.domain.usecase.ProcessGateDecisionUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProcessGateDecisionUseCaseTest {

    private class FakeParkingRepository : ParkingRepository {
        var lastUid: String? = null
        var lastDecision: GateDecision? = null
        var lastClearViolations: Boolean? = null

        override fun observeParkingSlots(): Flow<Resource<List<ParkingSlot>>> = emptyFlow()
        override fun observePendingExit(): Flow<Resource<ParkingSession?>> = emptyFlow()

        override suspend fun processGateDecision(
            uid: String,
            decision: GateDecision,
            clearViolations: Boolean
        ): Resource<Unit> {
            lastUid = uid
            lastDecision = decision
            lastClearViolations = clearViolations
            return Resource.Success(Unit)
        }

        override fun observeVehicleByCard(uid: String): Flow<Resource<ParkingSession?>> = emptyFlow()
        override fun observeSavedCardUid(): Flow<String?> = emptyFlow()
        override suspend fun saveCardUid(uid: String) = Unit
        override suspend fun clearSavedCardUid() = Unit
    }

    @Test
    fun approveWithFineCollected_clearsViolations() = runTest {
        val repo = FakeParkingRepository()
        val useCase = ProcessGateDecisionUseCase(repo)

        val result = useCase(
            uid = " 001 ",
            decision = GateDecision.APPROVE_OPEN,
            isFineCollected = true
        )

        assertTrue(result is Resource.Success)
        assertEquals("001", repo.lastUid)
        assertEquals(GateDecision.APPROVE_OPEN, repo.lastDecision)
        assertEquals(true, repo.lastClearViolations)
    }

    @Test
    fun approveWithoutFineCollected_preservesViolations() = runTest {
        val repo = FakeParkingRepository()
        val useCase = ProcessGateDecisionUseCase(repo)

        useCase(
            uid = "002",
            decision = GateDecision.APPROVE_OPEN,
            isFineCollected = false
        )

        assertEquals(GateDecision.APPROVE_OPEN, repo.lastDecision)
        assertFalse(repo.lastClearViolations!!)
    }

    @Test
    fun rejectKeepClosed_neverClearsViolationsEvenIfCheckboxChecked() = runTest {
        val repo = FakeParkingRepository()
        val useCase = ProcessGateDecisionUseCase(repo)

        useCase(
            uid = "003",
            decision = GateDecision.REJECT_KEEP_CLOSED,
            isFineCollected = true
        )

        assertEquals(GateDecision.REJECT_KEEP_CLOSED, repo.lastDecision)
        assertFalse(repo.lastClearViolations!!)
    }

    @Test
    fun blankUid_returnsErrorWithoutCallingRepository() = runTest {
        val repo = FakeParkingRepository()
        val useCase = ProcessGateDecisionUseCase(repo)

        val result = useCase(
            uid = "   ",
            decision = GateDecision.APPROVE_OPEN,
            isFineCollected = true
        )

        assertTrue(result is Resource.Error)
        assertEquals(null, repo.lastUid)
    }
}
