package com.example.smartparking.domain.usecase

import com.example.smartparking.core.common.Resource
import com.example.smartparking.domain.model.ParkingSession
import com.example.smartparking.domain.repository.ParkingRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Observes the vehicle session currently waiting for guard verification at the exit gate.
 */
class ObservePendingExitUseCase @Inject constructor(
    private val repository: ParkingRepository
) {
    operator fun invoke(): Flow<Resource<ParkingSession?>> {
        return repository.observePendingExit()
    }
}
