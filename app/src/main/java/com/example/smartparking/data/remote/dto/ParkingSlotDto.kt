package com.example.smartparking.data.remote.dto

import com.google.firebase.database.IgnoreExtraProperties
import com.google.firebase.database.PropertyName

@IgnoreExtraProperties
data class ParkingSlotDto(
    @get:PropertyName("slot_id")
    @set:PropertyName("slot_id")
    var slotId: String? = null,
    var status: String? = null,
    @get:PropertyName("current_uid")
    @set:PropertyName("current_uid")
    var currentUid: String? = null,
    @get:PropertyName("is_wrong_parking")
    @set:PropertyName("is_wrong_parking")
    var isWrongParking: Boolean? = null
)
