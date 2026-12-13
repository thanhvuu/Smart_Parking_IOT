package com.example.smartparking.domain.usecase

import com.example.smartparking.core.common.Resource
import com.example.smartparking.domain.model.ParkingSession
import com.example.smartparking.domain.repository.ParkingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

/**
 * Looks up and observes active vehicle location & entry photo by RFID card UID.
 */
class LookupVehicleByCardUseCase @Inject constructor(
    private val repository: ParkingRepository
) {
    operator fun invoke(uid: String): Flow<Resource<ParkingSession?>> {
        val normalizedUid = uid.trim()
        if (normalizedUid.isEmpty()) {
            return flowOf(Resource.Error("Vui lòng nhập mã số thẻ"))
        }
        return repository.observeVehicleByCard(normalizedUid)
    }
}
