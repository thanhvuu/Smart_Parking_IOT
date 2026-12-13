package com.example.smartparking.domain.model

enum class SessionStatus {
    IN_PARKING,
    PENDING_EXIT,
    OUT,
    UNKNOWN
}

data class ParkingSession(
    val uid: String,
    val fixedSlot: String,
    val actualSlot: String?,
    val status: SessionStatus,
    val imgIn: String?,
    val imgOut: String?,
    val timeIn: Long?,
    val timeOut: Long?,
    val violations: Int,
    val isPendingExit: Boolean
) {
    val effectiveSlot: String
        get() = actualSlot?.takeIf { it.isNotBlank() } ?: fixedSlot

    val hasViolations: Boolean
        get() = violations > 0

    val isParkedInWrongSlot: Boolean
        get() = !actualSlot.isNullOrBlank() &&
            fixedSlot.isNotBlank() &&
            !actualSlot.equals(fixedSlot, ignoreCase = true)

    val isInsideLot: Boolean
        get() = status == SessionStatus.IN_PARKING ||
            status == SessionStatus.PENDING_EXIT ||
            isPendingExit
}
