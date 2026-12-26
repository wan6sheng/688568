package com.project666.server

import kotlin.test.Test
import kotlin.test.assertEquals

class XxRequestHeartbeatDecoderTest {
    @Test
    fun decodesTwoRecoveredHeartbeatFields() {
        val payload = byteArrayOf(0x08, 0x2A, 0x10, 0x96.toByte(), 0x01)
        val decoded = XxRequestHeartbeatDecoder.decode(payload)
        assertEquals(42, decoded.ansiTime)
        assertEquals(150L, decoded.ansiMillisecondsTime)
    }

    @Test
    fun skipsUnknownVarintFields() {
        val payload = byteArrayOf(0x18, 0x01, 0x08, 0x2A)
        assertEquals(42, XxRequestHeartbeatDecoder.decode(payload).ansiTime)
    }
}
