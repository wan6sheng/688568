package com.project666.server

import kotlin.test.Test
import kotlin.test.assertEquals

class RoleResponseDecodersTest {
    @Test
    fun decodesSelectRoleResponse() {
        val payload = byteArrayOf(0x08, 0x00, 0x10, 0x96.toByte(), 0x01, 0x18, 0x05)
        val decoded = RoleResponseDecoders.decodeSelect(payload)
        assertEquals(0, decoded.result)
        assertEquals(150L, decoded.playerGuid)
        assertEquals(5, decoded.freezeMinute)
    }

    @Test
    fun decodesCreateRoleResponse() {
        val payload = byteArrayOf(
            0x08, 0x00,
            0x12, 0x03, 0x42, 0x6F, 0x62,
            0x18, 0x01,
            0x20, 0x02,
            0x28, 0x96.toByte(), 0x01,
            0x30, 0x03,
            0x38, 0x04,
            0x40, 0x05
        )
        val decoded = RoleResponseDecoders.decodeCreate(payload)
        assertEquals(0, decoded.createResult)
        assertEquals("Bob", decoded.name)
        assertEquals(1, decoded.sex)
        assertEquals(2, decoded.profession)
        assertEquals(150L, decoded.guid)
        assertEquals(3, decoded.hairVisual)
        assertEquals(4, decoded.faceVisual)
        assertEquals(5, decoded.bodyVisual)
    }
}
