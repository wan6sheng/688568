package com.project666.server

import kotlin.test.Test
import kotlin.test.assertEquals

class GcLoginRetDecoderTest {
    @Test
    fun decodesLoginResultAndInitialRoleLists() {
        val payload = byteArrayOf(
            0x08, 0x00,                         // result = SUCCESS
            0x30, 0x96.toByte(), 0x01,         // roleGuidList = [150]
            0x3A, 0x03, 0x42, 0x6F, 0x62,      // roleNameList = ["Bob"]
            0x40, 0x02,                         // profession = 2
            0x48, 0x0A,                         // level = 10
            0x50, 0x01                          // sex = 1
        )
        val decoded = GcLoginRetDecoder.decode(payload)
        assertEquals(0, decoded.result)
        assertEquals(listOf(150L), decoded.roleGuids)
        assertEquals(listOf("Bob"), decoded.roleNames)
        assertEquals(listOf(2), decoded.roleProfessions)
        assertEquals(listOf(10), decoded.roleLevels)
        assertEquals(listOf(1), decoded.roleSexes)
    }

    @Test
    fun decodesPackedRepeatedIntegers() {
        val payload = byteArrayOf(0x42, 0x03, 0x01, 0x02, 0x03) // field 8, packed [1,2,3]
        assertEquals(listOf(1, 2, 3), GcLoginRetDecoder.decode(payload).roleProfessions)
    }
}
