package com.example.smartparking

import com.example.smartparking.core.common.Resource
import com.example.smartparking.domain.model.GateDecision
import com.example.smartparking.domain.model.ParkingSession
import com.example.smartparking.domain.model.ParkingSlot
import com.example.smartparking.domain.model.SlotStatus
import com.example.smartparking.domain.repository.ParkingRepository
import com.example.smartparking.domain.usecase.ObserveParkingSlotsUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ObserveParkingSlotsUseCaseTest {

    private class StubRepository(
        private val slotsFlow: Flow<Resource<List<ParkingSlot>>>
    ) : ParkingRepository {
        override fun observeParkingSlots(): Flow<Resource<List<ParkingSlot>>> = slotsFlow
        override fun observePendingExit(): Flow<Resource<ParkingSession?>> = emptyFlow()
        override suspend fun processGateDecision(
            uid: String,
            decision: GateDecision,
            clearViolations: Boolean
        ): Resource<Unit> = Resource.Success(Unit)
        override fun observeVehicleByCard(uid: String): Flow<Resource<ParkingSession?>> = emptyFlow()
        override fun observeSavedCardUid(): Flow<String?> = emptyFlow()
        override suspend fun saveCardUid(uid: String) = Unit
        override suspend fun clearSavedCardUid() = Unit
    }

    @Test
    fun invoke_ordersA1ToE1AndFillsMissingSlotsWithEmpty() = runTest {
        val repo = StubRepository(
            flowOf(
                Resource.Success(
                    listOf(
                        ParkingSlot("E1", SlotStatus.WRONG_PARKING, "009"),
                        ParkingSlot("B1", SlotStatus.OCCUPIED, "001")
                    )
                )
            )
        )

        val result = ObserveParkingSlotsUseCase(repo)().first()

        assertTrue(result is Resource.Success)
        val slots = (result as Resource.Success).data
        assertEquals(listOf("A1", "B1", "C1", "D1", "E1"), slots.map { it.slotId })
        assertEquals(SlotStatus.EMPTY, slots[0].status)
        assertEquals(SlotStatus.OCCUPIED, slots[1].status)
        assertEquals("001", slots[1].currentUid)
        assertEquals(SlotStatus.EMPTY, slots[2].status)
        assertEquals(SlotStatus.EMPTY, slots[3].status)
        assertEquals(SlotStatus.WRONG_PARKING, slots[4].status)
    }
}
