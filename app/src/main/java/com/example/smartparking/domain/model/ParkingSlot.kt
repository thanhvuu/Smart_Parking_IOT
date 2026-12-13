package com.example.smartparking.domain.model

enum class SlotStatus {
    EMPTY,
    GUIDING,
    OCCUPIED,
    WRONG_PARKING
}

data class ParkingSlot(
    val slotId: String,
    val status: SlotStatus,
    val currentUid: String? = null
)
