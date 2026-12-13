package com.example.smartparking

import com.example.smartparking.data.mapper.ParkingMapper
import com.example.smartparking.data.remote.dto.ParkingSessionDto
import com.example.smartparking.data.remote.dto.ParkingSlotDto
import com.example.smartparking.domain.model.SessionStatus
import com.example.smartparking.domain.model.SlotStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ParkingMapperTest {

    private val mapper = ParkingMapper()

    @Test
    fun mapSlot_handlesWrongParkingFlagAndCaseNormalization() {
        val dto = ParkingSlotDto(
            slotId = "a1",
            status = "OCCUPIED",
            currentUid = " 001 ",
            isWrongParking = true
        )

        val slot = mapper.mapSlot(dto)
        assertNotNull(slot)
        assertEquals("A1", slot?.slotId)
        assertEquals(SlotStatus.WRONG_PARKING, slot?.status)
        assertEquals("001", slot?.currentUid)
    }

    @Test
    fun mapSession_infersPendingExitWhenImgOutPresentAndPendingExitNull() {
        val dto = ParkingSessionDto(
            uid = "001",
            fixedSlot = "a1",
            actualSlot = "b1",
            status = "IN_PARKING",
            imgIn = "https://example.com/in.jpg",
            imgOut = "https://example.com/out.jpg",
            timeIn = "1792458900",
            violations = -1L,
            pendingExit = null
        )

        val session = mapper.mapSession(dto)
        assertNotNull(session)
        assertTrue(session!!.isPendingExit)
        assertEquals(SessionStatus.PENDING_EXIT, session.status)
        assertEquals("A1", session.fixedSlot)
        assertEquals("B1", session.actualSlot)
        assertTrue(session.isParkedInWrongSlot)
        assertEquals(0, session.violations)
        assertEquals(1792458900L, session.timeIn)
    }

    @Test
    fun mapSession_respectsExplicitPendingExitFalseAfterRejection() {
        val dto = ParkingSessionDto(
            uid = "001",
            fixedSlot = "A1",
            actualSlot = "A1",
            status = "IN_PARKING",
            imgIn = "https://example.com/in.jpg",
            imgOut = "https://example.com/out.jpg",
            pendingExit = false
        )

        val session = mapper.mapSession(dto)
        assertNotNull(session)
        assertFalse(session!!.isPendingExit)
        assertEquals(SessionStatus.IN_PARKING, session.status)
        assertTrue(session.isInsideLot)
    }

    @Test
    fun mapSlot_returnsNullWhenSlotIdMissing() {
        assertNull(mapper.mapSlot(ParkingSlotDto(slotId = "   ")))
    }
}
