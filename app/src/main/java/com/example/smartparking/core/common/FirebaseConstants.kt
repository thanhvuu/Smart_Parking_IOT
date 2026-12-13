package com.example.smartparking.core.common

/**
 * Firebase Realtime Database node names, JSON field keys, and canonical domain values.
 */
object FirebaseConstants {
    // Root RTDB nodes matching the live ESP32/Firebase schema
    const val NODE_PARKING_SLOTS = "slots"
    const val NODE_SESSIONS = "cards"
    const val NODE_GATE_COMMAND = "gate_action"
    const val NODE_CURRENT_EXIT = "current_exit"
    const val NODE_SYSTEM = "system"

    // Fixed 5 parking slots in the mini-apartment lot
    val SLOT_IDS = listOf("A1", "B1", "C1", "D1", "E1")

    // Parking slot JSON fields
    const val FIELD_SLOT_ID = "slot_id"
    const val FIELD_STATE = "state"
    const val FIELD_CURRENT_UID = "current_uid"
    const val FIELD_IS_WRONG_PARKING = "is_wrong_parking"

    // Card / Parking session JSON fields
    const val FIELD_UID = "uid"
    const val FIELD_ID_THE = "id_the"
    const val FIELD_FIXED_SLOT = "fixed_slot"
    const val FIELD_ACTUAL_SLOT = "actual_slot"
    const val FIELD_STATUS = "status"
    const val FIELD_IMG_IN = "img_in"
    const val FIELD_IMG_IN_URL = "img_in_url"
    const val FIELD_IMG_OUT = "img_out"
    const val FIELD_IMG_OUT_URL = "img_out_url"
    const val FIELD_TIME_IN = "time_in"
    const val FIELD_TIME_OUT = "time_out"
    const val FIELD_VIOLATIONS = "violations"
    const val FIELD_PENDING_EXIT = "pending_exit"

    // Gate command JSON fields
    const val FIELD_COMMAND = "command"
    const val FIELD_CLEAR_VIOLATIONS = "clear_violations"
    const val FIELD_TIMESTAMP = "timestamp"

    // Canonical session status values written back to Firebase
    const val SESSION_STATUS_IN_PARKING = "IN"
    const val SESSION_STATUS_PENDING_EXIT = "PENDING_EXIT"
    const val SESSION_STATUS_OUT = "OUT"
}
