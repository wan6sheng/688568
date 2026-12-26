package com.project666.server

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

class GamePacketCodecTest {
    @Test
    fun encodesBigEndianTotalLengthAndMessageId() {
        val frame = GamePacketCodec.encode(1, byteArrayOf(0xAA.toByte(), 0xBB.toByte()))
        assertContentEquals(
            byteArrayOf(0, 0, 0, 8, 0, 1, 0xAA.toByte(), 0xBB.toByte()),
            frame
        )
    }

    @Test
    fun xorBypassesOnlyIdsOneThroughFour() {
        val plain = byteArrayOf(0x10, 0x20, 0x30)
        val bypass = GamePacketCodec.encode(4, plain)
        assertContentEquals(plain, GamePacketCodec.decode(bypass).payload)
        val encrypted = GamePacketCodec.encode(5, plain)
        assertContentEquals(
            byteArrayOf(0x33, 0x5B, 0x03),
            encrypted.copyOfRange(GamePacketCodec.HEADER_SIZE, encrypted.size)
        )
        assertContentEquals(plain, GamePacketCodec.decode(encrypted).payload)
    }

    @Test
    fun repeatsXorKeyForOtherMessageIds() {
        val key = byteArrayOf(0xAA.toByte(), 0xBB.toByte())
        val plain = byteArrayOf(0x10, 0x20, 0x30)
        val frame = GamePacketCodec.encode(5, plain, key)
        assertContentEquals(byteArrayOf(0xBA.toByte(), 0x9B.toByte(), 0x9A.toByte()), frame.copyOfRange(6, frame.size))
        assertContentEquals(plain, GamePacketCodec.decode(frame, key).payload)
    }

    @Test
    fun streamDecoderHandlesSplitHeaderAndMultipleFrames() {
        val first = GamePacketCodec.encode(1, byteArrayOf(1, 2))
        val second = GamePacketCodec.encode(2, byteArrayOf(3))
        val decoder = GamePacketStreamDecoder()
        assertEquals(emptyList(), decoder.feed(first.copyOfRange(0, 3)))
        assertEquals(3, decoder.bufferedBytes())
        val decoded = decoder.feed(first.copyOfRange(3, first.size) + second)
        assertEquals(listOf(1, 2), decoded.map { it.messageId })
        assertContentEquals(byteArrayOf(1, 2), decoded[0].payload)
        assertContentEquals(byteArrayOf(3), decoded[1].payload)
        assertEquals(0, decoder.bufferedBytes())
    }
}
