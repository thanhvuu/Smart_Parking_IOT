package com.example.smartparking.data.mapper

import com.example.smartparking.data.remote.dto.ParkingSessionDto
import com.example.smartparking.data.remote.dto.ParkingSlotDto
import com.example.smartparking.domain.model.ParkingSession
import com.example.smartparking.domain.model.ParkingSlot
import com.example.smartparking.domain.model.SessionStatus
import com.example.smartparking.domain.model.SlotStatus
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Maps remote Firebase DTOs into clean, null-safe domain models.
 */
@Singleton
class ParkingMapper @Inject constructor() {

    fun mapSlot(dto: ParkingSlotDto): ParkingSlot? {
        val slotId = dto.slotId?.trim()?.uppercase()?.takeIf { it.isNotEmpty() } ?: return null
        val mappedStatus = if (dto.isWrongParking == true) {
            SlotStatus.WRONG_PARKING
        } else {
            parseSlotStatus(dto.status)
        }

        return ParkingSlot(
            slotId = slotId,
            status = mappedStatus,
            currentUid = dto.currentUid?.trim()?.takeIf { it.isNotEmpty() }
        )
    }

    fun mapSession(dto: ParkingSessionDto): ParkingSession? {
        val uid = dto.idThe?.trim()?.takeIf { it.isNotEmpty() }
            ?: dto.uid?.trim()?.takeIf { it.isNotEmpty() }
            ?: return null
        val status = parseSessionStatus(dto.status)
        val imgOut = dto.imgOut?.trim()?.takeIf { it.isNotEmpty() }
        val isPendingExit = dto.pendingExit ?: (
            status == SessionStatus.PENDING_EXIT ||
                (status == SessionStatus.IN_PARKING && imgOut != null)
            )

        val resolvedStatus = if (isPendingExit && status != SessionStatus.OUT) {
            SessionStatus.PENDING_EXIT
        } else {
            status
        }

        return ParkingSession(
            uid = uid,
            fixedSlot = dto.fixedSlot?.trim()?.uppercase().orEmpty(),
            actualSlot = dto.actualSlot?.trim()?.uppercase()?.takeIf { it.isNotEmpty() },
            status = resolvedStatus,
            imgIn = dto.imgIn?.trim()?.takeIf { it.isNotEmpty() },
            imgOut = imgOut,
            timeIn = parseTimestamp(dto.timeIn),
            timeOut = parseTimestamp(dto.timeOut),
            violations = (dto.violations ?: 0L).coerceAtLeast(0L).toInt(),
            isPendingExit = isPendingExit
        )
    }

    private fun parseSlotStatus(raw: String?): SlotStatus {
        return when (raw?.trim()?.uppercase()) {
            "GUIDING", "INVITED", "WAITING", "DANG_DAN", "GREEN", "1" -> SlotStatus.GUIDING
            "OCCUPIED", "PARKED", "BUSY", "CO_XE", "RED", "2" -> SlotStatus.OCCUPIED
            "WRONG_PARKING", "WRONG", "VIOLATION", "ALARM", "ERROR", "DO_SAI", "3" ->
                SlotStatus.WRONG_PARKING

            else -> SlotStatus.EMPTY // Includes "IDLE", "EMPTY", etc.
        }
    }

    private fun parseSessionStatus(raw: String?): SessionStatus {
        return when (raw?.trim()?.uppercase()) {
            "IN_PARKING", "IN", "PARKED", "INSIDE", "TRONG_BAI", "TRONG BÃI", "ACTIVE" ->
                SessionStatus.IN_PARKING

            "PENDING_EXIT", "WAITING_EXIT", "EXIT_PENDING", "WAIT_EXIT", "CHO_RA", "CHỜ RA" ->
                SessionStatus.PENDING_EXIT

            "OUT", "OUTSIDE", "COMPLETED", "EXITED", "CLOSED", "NGOAI_BAI", "NGOÀI BÃI" ->
                SessionStatus.OUT

            else -> SessionStatus.UNKNOWN
        }
    }

    private fun parseTimestamp(raw: Any?): Long? {
        return when (raw) {
            is Number -> raw.toLong().takeIf { it > 0L }
            is String -> raw.trim().toLongOrNull()?.takeIf { it > 0L }
            else -> null
        }
    }
}
