package com.project666.server

import kotlin.test.Test
import kotlin.test.assertEquals

class LoginPacketMessagesTest {
    @Test
    fun decodesCgLoginAccountAndToken() {
        val payload = GameProtoWriter().also {
            it.int32(1, 2)
            it.string(6, "local-user")
            it.string(7, "local-token")
            it.string(15, "Android")
        }.toByteArray()
        val decoded = CgLoginDecoder.decode(payload)
        assertEquals("local-user", decoded.accountName)
        assertEquals("local-token", decoded.token)
    }

    @Test
    fun buildsMinimalSuccessfulLoginRetWithEmptyRoleLists() {
        val payload = GcLoginRetPayload().toPayload()
        // Field 1 result=0, then world-state flags all false.
        val decoded = GcLoginRetPayloadDecoderForTest.decode(payload)
        assertEquals(0, decoded)
    }
}

private object GcLoginRetPayloadDecoderForTest {
    fun decode(payload: ByteArray): Int {
        var p = 0
        var result = -1
        while (p < payload.size) {
            var tag = 0
            var shift = 0
            while (true) {
                val b = payload[p++].toInt() and 0xFF
                tag = tag or ((b and 0x7F) shl shift)
                if ((b and 0x80) == 0) break
                shift += 7
            }
            val field = tag ushr 3
            when (tag and 7) {
                0 -> {
                    var value = 0L
                    shift = 0
                    while (true) {
                        val b = payload[p++].toInt() and 0xFF
                        value = value or ((b and 0x7F).toLong() shl shift)
                        if ((b and 0x80) == 0) break
                        shift += 7
                    }
                    if (field == 1) result = value.toInt()
                }
                2 -> {
                    var n = 0
                    shift = 0
                    while (true) {
                        val b = payload[p++].toInt() and 0xFF
                        n = n or ((b and 0x7F) shl shift)
                        if ((b and 0x80) == 0) break
                        shift += 7
                    }
                    p += n
                }
                1 -> p += 8
                5 -> p += 4
                else -> error("unsupported wire type")
            }
        }
        return result
    }
}
