package com.example.smartparking.domain.usecase

import com.example.smartparking.core.common.Resource
import com.example.smartparking.domain.model.GateDecision
import com.example.smartparking.domain.repository.ParkingRepository
import javax.inject.Inject

/**
 * Processes the guard's exit verification decision:
 * - APPROVE_OPEN: sends gate open command; clears violations only if fine collection is confirmed,
 *   otherwise preserves the violation count for future visits.
 * - REJECT_KEEP_CLOSED: sends keep-closed command and never clears violations.
 */
class ProcessGateDecisionUseCase @Inject constructor(
    private val repository: ParkingRepository
) {
    suspend operator fun invoke(
        uid: String,
        decision: GateDecision,
        isFineCollected: Boolean
    ): Resource<Unit> {
        val normalizedUid = uid.trim()
        if (normalizedUid.isEmpty()) {
            return Resource.Error("Mã thẻ RFID không hợp lệ")
        }

        val shouldClearViolations = decision == GateDecision.APPROVE_OPEN && isFineCollected
        return repository.processGateDecision(
            uid = normalizedUid,
            decision = decision,
            clearViolations = shouldClearViolations
        )
    }
}
