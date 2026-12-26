package com.project666.offlineserver.protocol

import java.io.ByteArrayOutputStream

/**
 * Outer packet codec recovered from the matching Zhuxian 2.1198.0 NetworkLogic:
 * [4-byte big-endian total length][2-byte big-endian message ID][payload].
 *
 * IDs 1..4 bypass the game's repeating XOR transform. Other IDs use the
 * recovered 8-byte ASCII key from GameProtocolCrypto.
 */
data class GamePacket(val messageId: Int, val payload: ByteArray)

object GamePacketCodec {
    const val HEADER_SIZE = 6
    const val MAX_PACKET_SIZE = 262_144
    const val MAX_STREAM_BUFFER_SIZE = 524_288

    fun encode(
        messageId: Int,
        payload: ByteArray,
        xorKey: ByteArray? = GameProtocolCrypto.keyCopy(),
        xorKeySize: Int = xorKey?.size ?: 0
    ): ByteArray {
        require(messageId in 0..0xFFFF) { "messageId must fit in 2 bytes" }
        val totalLength = payload.size + HEADER_SIZE
        require(totalLength <= MAX_PACKET_SIZE) { "packet exceeds game maximum" }
        val body = transformPayload(messageId, payload, xorKey, xorKeySize)
        return ByteArray(totalLength).also { out ->
            writeIntBigEndian(out, 0, totalLength)
            out[4] = (messageId ushr 8).toByte()
            out[5] = messageId.toByte()
            body.copyInto(out, HEADER_SIZE)
        }
    }

    fun decode(
        frame: ByteArray,
        xorKey: ByteArray? = GameProtocolCrypto.keyCopy(),
        xorKeySize: Int = xorKey?.size ?: 0
    ): GamePacket {
        require(frame.size >= HEADER_SIZE) { "incomplete packet header" }
        val declaredLength = readIntBigEndian(frame, 0)
        require(declaredLength in HEADER_SIZE..MAX_PACKET_SIZE) { "invalid packet length: $declaredLength" }
        require(frame.size == declaredLength) { "frame length does not match declared length" }
        val messageId = ((frame[4].toInt() and 0xFF) shl 8) or (frame[5].toInt() and 0xFF)
        val encryptedPayload = frame.copyOfRange(HEADER_SIZE, declaredLength)
        val payload = transformPayload(messageId, encryptedPayload, xorKey, xorKeySize)
        return GamePacket(messageId, payload)
    }

    internal fun transformPayload(
        messageId: Int,
        payload: ByteArray,
        xorKey: ByteArray?,
        xorKeySize: Int
    ): ByteArray {
        if (messageId in 1..4 || payload.isEmpty()) return payload.copyOf()
        require(xorKey != null && xorKey.isNotEmpty()) {
            "XOR key is required for message ID $messageId"
        }
        require(xorKeySize in 1..xorKey.size) { "invalid XOR key size" }
        return ByteArray(payload.size) { index ->
            (payload[index].toInt() xor xorKey[index % xorKeySize].toInt()).toByte()
        }
    }

    internal fun readIntBigEndian(bytes: ByteArray, offset: Int): Int =
        ((bytes[offset].toInt() and 0xFF) shl 24) or
            ((bytes[offset + 1].toInt() and 0xFF) shl 16) or
            ((bytes[offset + 2].toInt() and 0xFF) shl 8) or
            (bytes[offset + 3].toInt() and 0xFF)

    internal fun writeIntBigEndian(bytes: ByteArray, offset: Int, value: Int) {
        bytes[offset] = (value ushr 24).toByte()
        bytes[offset + 1] = (value ushr 16).toByte()
        bytes[offset + 2] = (value ushr 8).toByte()
        bytes[offset + 3] = value.toByte()
    }
}

/** Per-connection decoder. It retains incomplete TCP data between feed() calls. */
class GamePacketStreamDecoder(
    private val xorKey: ByteArray? = GameProtocolCrypto.keyCopy(),
    private val xorKeySize: Int = xorKey?.size ?: 0
) {
    private var pending = ByteArray(0)

    fun feed(chunk: ByteArray): List<GamePacket> {
        if (chunk.isEmpty()) return emptyList()
        require(pending.size.toLong() + chunk.size <= GamePacketCodec.MAX_STREAM_BUFFER_SIZE.toLong()) {
            "receive buffer exceeds game stream maximum"
        }
        pending += chunk
        val packets = ArrayList<GamePacket>()
        var consumed = 0
        while (pending.size - consumed >= 4) {
            val length = GamePacketCodec.readIntBigEndian(pending, consumed)
            require(length in GamePacketCodec.HEADER_SIZE..GamePacketCodec.MAX_PACKET_SIZE) {
                "invalid packet length: $length"
            }
            if (pending.size - consumed < length) break
            val frame = pending.copyOfRange(consumed, consumed + length)
            packets += GamePacketCodec.decode(frame, xorKey, xorKeySize)
            consumed += length
        }
        if (consumed > 0) pending = pending.copyOfRange(consumed, pending.size)
        return packets
    }

    fun bufferedBytes(): Int = pending.size
}
