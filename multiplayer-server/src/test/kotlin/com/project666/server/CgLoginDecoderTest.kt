package com.project666.server

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertFailsWith

class CgLoginDecoderTest {
    @Test
    fun decodesAllSeventeenKnownLoginFields() {
        val bytes = byteArrayOf(
            0x08, 0x01, 0x10, 0x02, 0x18, 0x03, 0x20, 0x01, 0x28, 0x04,
            0x32, 0x03, 0x61, 0x63, 0x63,
            0x3a, 0x03, 0x74, 0x6f, 0x6b,
            0x40, 0x05,
            0x4a, 0x02, 0x6d, 0x31,
            0x50, 0x06, 0x58, 0x07,
            0x62, 0x01, 0x70,
            0x6a, 0x01, 0x61,
            0x70, 0x08,
            0x7a, 0x02, 0x70, 0x68,
            0x80.toByte(), 0x01, 0x01,
            0x88.toByte(), 0x01, 0x09
        )
        val login = CgLoginDecoder.decode(bytes)
        assertEquals(1, login.loginType)
        assertEquals(2, login.gameVersion)
        assertEquals(3, login.programVersion)
        assertEquals(true, login.forceEnter)
        assertEquals(4, login.maxPacketId)
        assertEquals("acc", login.accountName)
        assertEquals("tok", login.token)
        assertEquals(5, login.bios)
        assertEquals("m1", login.biMac)
        assertEquals(6, login.rapidValidateCode)
        assertEquals(7L, login.autoSelectRoleGuid)
        assertEquals("p", login.onePushId)
        assertEquals("a", login.accountActivation)
        assertEquals(8, login.mediaId)
        assertEquals("ph", login.phoneModel)
        assertEquals(true, login.mumu)
        assertEquals(9, login.deviceType)
    }

    @Test
    fun skipsUnknownFieldsAndAllowsOmittedOptionalFields() {
        val login = CgLoginDecoder.decode(byteArrayOf(0x08, 0x02, 0x98.toByte(), 0x06, 0x7b))
        assertEquals(2, login.loginType)
        assertNull(login.accountName)
    }

    @Test
    fun rejectsWrongWireTypeAndTruncatedString() {
        assertFailsWith<IllegalArgumentException> {
            CgLoginDecoder.decode(byteArrayOf(0x0a, 0x01, 0x00))
        }
        assertFailsWith<IllegalArgumentException> {
            CgLoginDecoder.decode(byteArrayOf(0x32, 0x03, 0x61))
        }
    }
}
