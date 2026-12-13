package com.example.smartparking.domain.usecase

import com.example.smartparking.core.common.FirebaseConstants
import com.example.smartparking.core.common.Resource
import com.example.smartparking.domain.model.ParkingSlot
import com.example.smartparking.domain.model.SlotStatus
import com.example.smartparking.domain.repository.ParkingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Observes realtime status of the 5 parking slots (A1..E1), ordered canonically.
 */
class ObserveParkingSlotsUseCase @Inject constructor(
    private val repository: ParkingRepository
) {
    operator fun invoke(): Flow<Resource<List<ParkingSlot>>> {
        return repository.observeParkingSlots().map { resource ->
            when (resource) {
                is Resource.Success -> {
                    val slotMap = resource.data.associateBy { it.slotId.uppercase() }
                    val orderedSlots = FirebaseConstants.SLOT_IDS.map { id ->
                        slotMap[id] ?: ParkingSlot(
                            slotId = id,
                            status = SlotStatus.EMPTY,
                            currentUid = null
                        )
                    }
                    Resource.Success(orderedSlots)
                }

                is Resource.Error -> resource
                Resource.Loading -> Resource.Loading
            }
        }
    }
}
