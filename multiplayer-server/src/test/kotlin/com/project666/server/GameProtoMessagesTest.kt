package com.project666.server

import kotlin.test.Test
import kotlin.test.assertContentEquals

class GameProtoMessagesTest {
    @Test
    fun encodesHeartbeatRequestFieldsOneAndTwo() {
        val payload = XxRequestHeartbeat(ansiTime = 1, ansiMillisecondsTime = 150).toPayload()
        assertContentEquals(byteArrayOf(0x08, 0x01, 0x10, 0x96.toByte(), 0x01), payload)
        val frame = GamePacketCodec.encode(3, payload)
        assertContentEquals(payload, GamePacketCodec.decode(frame).payload)
    }

    @Test
    fun encodesHeartbeatResponseFieldsOneAndTwo() {
        val payload = XxResponseHeartbeat(ansiMillisecondsTime = 150, tickMillisecondsTime = 300).toPayload()
        assertContentEquals(
            byteArrayOf(0x08, 0x96.toByte(), 0x01, 0x10, 0xAC.toByte(), 0x02),
            payload
        )
        val frame = GamePacketCodec.encode(4, payload)
        assertContentEquals(payload, GamePacketCodec.decode(frame).payload)
    }

    @Test
    fun encodesLoginFieldNumbersAndLengthDelimitedStrings() {
        val payload = CgLogin(
            loginType = 1,
            accountName = "a",
            token = "t",
            mumu = false,
            deviceType = 2
        ).toPayload()
        assertContentEquals(
            byteArrayOf(0x08, 0x01, 0x32, 0x01, 0x61, 0x3A, 0x01, 0x74, 0x80.toByte(), 0x01, 0x00, 0x88.toByte(), 0x01, 0x02),
            payload
        )
        val frame = GamePacketCodec.encode(1, payload)
        assertContentEquals(payload, GamePacketCodec.decode(frame).payload)
    }

    @Test
    fun omitsUnsetOptionalLoginFieldsButEncodesExplicitFalseAndZero() {
        val payload = CgLogin(forceEnter = false, maxPacketId = 0).toPayload()
        assertContentEquals(byteArrayOf(0x20, 0x00, 0x28, 0x00), payload)
    }
}
