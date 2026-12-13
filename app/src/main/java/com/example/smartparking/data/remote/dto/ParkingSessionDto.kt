package com.example.smartparking.data.remote.dto

import com.google.firebase.database.IgnoreExtraProperties
import com.google.firebase.database.PropertyName

@IgnoreExtraProperties
data class ParkingSessionDto(
    var uid: String? = null,
    @get:PropertyName("id_the")
    @set:PropertyName("id_the")
    var idThe: String? = null,
    @get:PropertyName("fixed_slot")
    @set:PropertyName("fixed_slot")
    var fixedSlot: String? = null,
    @get:PropertyName("actual_slot")
    @set:PropertyName("actual_slot")
    var actualSlot: String? = null,
    var status: String? = null,
    @get:PropertyName("img_in")
    @set:PropertyName("img_in")
    var imgIn: String? = null,
    @get:PropertyName("img_out")
    @set:PropertyName("img_out")
    var imgOut: String? = null,
    @get:PropertyName("time_in")
    @set:PropertyName("time_in")
    var timeIn: Any? = null,
    @get:PropertyName("time_out")
    @set:PropertyName("time_out")
    var timeOut: Any? = null,
    var violations: Long? = null,
    @get:PropertyName("pending_exit")
    @set:PropertyName("pending_exit")
    var pendingExit: Boolean? = null
)
