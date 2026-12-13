package com.example.smartparking.domain.repository

import com.example.smartparking.core.common.Resource
import com.example.smartparking.domain.model.GateDecision
import com.example.smartparking.domain.model.ParkingSession
import com.example.smartparking.domain.model.ParkingSlot
import kotlinx.coroutines.flow.Flow

interface ParkingRepository {
    fun observeParkingSlots(): Flow<Resource<List<ParkingSlot>>>
    fun observePendingExit(): Flow<Resource<ParkingSession?>>
    suspend fun processGateDecision(
        uid: String,
        decision: GateDecision,
        clearViolations: Boolean
    ): Resource<Unit>

    fun observeVehicleByCard(uid: String): Flow<Resource<ParkingSession?>>
    fun observeSavedCardUid(): Flow<String?>
    suspend fun saveCardUid(uid: String)
    suspend fun clearSavedCardUid()
}
