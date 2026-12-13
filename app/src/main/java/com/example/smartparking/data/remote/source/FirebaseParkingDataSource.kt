package com.example.smartparking.data.remote.source

import androidx.annotation.Nullable
import com.example.smartparking.core.common.FirebaseConstants
import com.example.smartparking.core.common.Resource
import com.example.smartparking.data.remote.dto.ParkingSessionDto
import com.example.smartparking.data.remote.dto.ParkingSlotDto
import com.example.smartparking.domain.model.GateDecision
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Bridges Firebase Realtime Database listeners into Kotlin Flows and performs gate/session writes.
 */
@Singleton
class FirebaseParkingDataSource @Inject constructor(
    @param:Nullable private val database: FirebaseDatabase?
) {

    fun observeCurrentExit(): Flow<Resource<ParkingSessionDto?>> {
        val db = database ?: return flowOf(Resource.Error(MISSING_FIREBASE_CONFIG_MSG))

        return callbackFlow {
            trySend(Resource.Loading)
            val exitRef = db.getReference(FirebaseConstants.NODE_GATE_COMMAND)
                .child(FirebaseConstants.NODE_CURRENT_EXIT)

            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val dto = if (snapshot.exists()) {
                        snapshot.toParkingSessionDto()?.copy(pendingExit = true)
                    } else {
                        null
                    }
                    trySend(Resource.Success(dto))
                }

                override fun onCancelled(error: DatabaseError) {
                    trySend(
                        Resource.Error(
                            message = error.message.ifBlank { "Lỗi đọc dữ liệu cổng ra" },
                            throwable = error.toException()
                        )
                    )
                }
            }

            exitRef.addValueEventListener(listener)
            awaitClose { exitRef.removeEventListener(listener) }
        }
    }
    fun observeParkingSlots(): Flow<Resource<List<ParkingSlotDto>>> {
        val db = database ?: return flowOf(
            Resource.Error(MISSING_FIREBASE_CONFIG_MSG)
        )

        return callbackFlow {
            trySend(Resource.Loading)
            val slotsRef = db.getReference(FirebaseConstants.NODE_PARKING_SLOTS)

            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val slots = snapshot.children.mapNotNull { child ->
                        child.toParkingSlotDto()
                    }
                    trySend(Resource.Success(slots))
                }

                override fun onCancelled(error: DatabaseError) {
                    trySend(
                        Resource.Error(
                            message = error.message.ifBlank { "Lỗi đọc trạng thái ô đỗ" },
                            throwable = error.toException()
                        )
                    )
                }
            }

            slotsRef.addValueEventListener(listener)
            awaitClose { slotsRef.removeEventListener(listener) }
        }
    }

    fun observeSessions(): Flow<Resource<List<ParkingSessionDto>>> {
        val db = database ?: return flowOf(
            Resource.Error(MISSING_FIREBASE_CONFIG_MSG)
        )

        return callbackFlow {
            trySend(Resource.Loading)
            val sessionsRef = db.getReference(FirebaseConstants.NODE_SESSIONS)

            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val sessions = snapshot.children.mapNotNull { child ->
                        child.toParkingSessionDto()
                    }
                    trySend(Resource.Success(sessions))
                }

                override fun onCancelled(error: DatabaseError) {
                    trySend(
                        Resource.Error(
                            message = error.message.ifBlank { "Lỗi đọc dữ liệu lượt gửi xe" },
                            throwable = error.toException()
                        )
                    )
                }
            }

            sessionsRef.addValueEventListener(listener)
            awaitClose { sessionsRef.removeEventListener(listener) }
        }
    }

    suspend fun sendGateDecision(
        uid: String,
        decision: GateDecision,
        clearViolations: Boolean
    ): Resource<Unit> {
        val db = database ?: return Resource.Error(MISSING_FIREBASE_CONFIG_MSG)

        return runCatching {
            val gateCommandPayload = mapOf(
                FirebaseConstants.FIELD_UID to uid,
                FirebaseConstants.FIELD_COMMAND to decision.name,
                FirebaseConstants.FIELD_CLEAR_VIOLATIONS to clearViolations,
                FirebaseConstants.FIELD_TIMESTAMP to ServerValue.TIMESTAMP
            )
            db.getReference(FirebaseConstants.NODE_GATE_COMMAND)
                .setValue(gateCommandPayload)
                .await()

            val sessionUpdates = mutableMapOf<String, Any>(
                FirebaseConstants.FIELD_PENDING_EXIT to false
            )
            when (decision) {
                GateDecision.APPROVE_OPEN -> {
                    sessionUpdates[FirebaseConstants.FIELD_STATUS] =
                        FirebaseConstants.SESSION_STATUS_OUT
                    sessionUpdates[FirebaseConstants.FIELD_TIME_OUT] = ServerValue.TIMESTAMP
                    if (clearViolations) {
                        sessionUpdates[FirebaseConstants.FIELD_VIOLATIONS] = 0
                    }
                }

                GateDecision.REJECT_KEEP_CLOSED -> {
                    sessionUpdates[FirebaseConstants.FIELD_STATUS] =
                        FirebaseConstants.SESSION_STATUS_IN_PARKING
                }
            }

            val sessionsRef = db.getReference(FirebaseConstants.NODE_SESSIONS)
            val directSnapshot = sessionsRef.child(uid).get().await()
            if (directSnapshot.exists()) {
                sessionsRef.child(uid).updateChildren(sessionUpdates).await()
            } else {
                val querySnapshot = sessionsRef
                    .orderByChild(FirebaseConstants.FIELD_UID)
                    .equalTo(uid)
                    .get()
                    .await()
                for (child in querySnapshot.children) {
                    child.ref.updateChildren(sessionUpdates).await()
                }
            }

            Resource.Success(Unit)
        }.getOrElse { error ->
            Resource.Error(
                message = error.localizedMessage ?: "Không thể gửi lệnh điều khiển cổng",
                throwable = error
            )
        }
    }

    private fun DataSnapshot.toParkingSlotDto(): ParkingSlotDto? {
        val keyId = key?.takeIf { it.isNotBlank() }
        if (value is String) {
            return ParkingSlotDto(
                slotId = keyId,
                status = value as? String,
                currentUid = null,
                isWrongParking = null
            )
        }
        val slotId = readString(FirebaseConstants.FIELD_SLOT_ID, "slotId") ?: keyId
        if (slotId.isNullOrBlank()) return null

        return ParkingSlotDto(
            slotId = slotId,
            status = readString(FirebaseConstants.FIELD_STATE, FirebaseConstants.FIELD_STATUS),
            currentUid = readString(FirebaseConstants.FIELD_CURRENT_UID, "currentUid"),
            isWrongParking = readBoolean(FirebaseConstants.FIELD_IS_WRONG_PARKING, "isWrongParking")
        )
    }

    private fun DataSnapshot.toParkingSessionDto(): ParkingSessionDto? {
        if (!exists() || value == null) return null
        val uid = readString(FirebaseConstants.FIELD_UID) ?: key
        if (uid.isNullOrBlank()) return null

        return ParkingSessionDto(
            uid = uid,
            idThe = readString(FirebaseConstants.FIELD_ID_THE),
            fixedSlot = readString(FirebaseConstants.FIELD_FIXED_SLOT, "fixedSlot"),
            actualSlot = readString(FirebaseConstants.FIELD_ACTUAL_SLOT, "actualSlot"),
            status = readString(FirebaseConstants.FIELD_STATUS),
            imgIn = readString(
                FirebaseConstants.FIELD_IMG_IN_URL,
                FirebaseConstants.FIELD_IMG_IN,
                "imgIn"
            ),
            imgOut = readString(
                FirebaseConstants.FIELD_IMG_OUT_URL,
                FirebaseConstants.FIELD_IMG_OUT,
                "imgOut"
            ),
            timeIn = readAny(FirebaseConstants.FIELD_TIME_IN, "timeIn"),
            timeOut = readAny(FirebaseConstants.FIELD_TIME_OUT, "timeOut"),
            violations = readLong(FirebaseConstants.FIELD_VIOLATIONS),
            pendingExit = readBoolean(FirebaseConstants.FIELD_PENDING_EXIT, "pendingExit")
        )
    }

    private fun DataSnapshot.readString(vararg keys: String): String? {
        for (k in keys) {
            val v = child(k).value
            if (v != null) {
                val text = v.toString().trim()
                if (text.isNotEmpty() && !text.equals("null", ignoreCase = true)) {
                    return text
                }
            }
        }
        return null
    }

    private fun DataSnapshot.readBoolean(vararg keys: String): Boolean? {
        for (k in keys) {
            val v = child(k).value ?: continue
            when (v) {
                is Boolean -> return v
                is Number -> return v.toInt() != 0
                is String -> return v.equals("true", ignoreCase = true) || v == "1"
            }
        }
        return null
    }

    private fun DataSnapshot.readLong(vararg keys: String): Long? {
        for (k in keys) {
            val v = child(k).value ?: continue
            when (v) {
                is Number -> return v.toLong()
                is String -> v.toLongOrNull()?.let { return it }
            }
        }
        return null
    }

    private fun DataSnapshot.readAny(vararg keys: String): Any? {
        for (k in keys) {
            val v = child(k).value
            if (v != null) return v
        }
        return null
    }

    companion object {
        private const val MISSING_FIREBASE_CONFIG_MSG =
            "Chưa cấu hình Firebase (thiếu app/google-services.json). Hãy thêm file cấu hình để đồng bộ dữ liệu realtime."
    }
}
