package com.example.smartparking.presentation.guard

import com.example.smartparking.core.common.FirebaseConstants
import com.example.smartparking.domain.model.ParkingSession
import com.example.smartparking.domain.model.ParkingSlot
import com.example.smartparking.domain.model.SlotStatus

data class GuardUiState(
    val slots: List<ParkingSlot> = FirebaseConstants.SLOT_IDS.map {
        ParkingSlot(slotId = it, status = SlotStatus.EMPTY)
    },
    val isSlotsLoading: Boolean = true,
    val pendingExitSession: ParkingSession? = null,
    val isPendingExitLoading: Boolean = true,
    val isFineCollected: Boolean = false,
    val isProcessingDecision: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null
) {
    val wrongParkingSlots: List<ParkingSlot>
        get() = slots.filter { it.status == SlotStatus.WRONG_PARKING }

    val hasWrongParkingAlert: Boolean
        get() = wrongParkingSlots.isNotEmpty()
}

sealed interface GuardIntent {
    data class ToggleFineCollected(val collected: Boolean) : GuardIntent
    data object ApproveOpenGate : GuardIntent
    data object RejectKeepClosed : GuardIntent
    data object Refresh : GuardIntent
    data object DismissError : GuardIntent
}

sealed interface GuardEffect {
    data class ShowSnackbar(val message: String) : GuardEffect
    data class WrongParkingAlert(val slotIds: List<String>) : GuardEffect
}
