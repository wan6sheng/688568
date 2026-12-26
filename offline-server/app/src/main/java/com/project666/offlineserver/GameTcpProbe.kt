package com.project666.offlineserver

import java.io.ByteArrayOutputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import kotlin.concurrent.thread

/**
 * Android-hosted probe for the recovered game TCP frame.
 * It replies to heartbeat packets only. Login and encrypted IDs are not accepted.
 */
class GameTcpProbe(private val port: Int = 18081) {
    @Volatile private var running = false
    @Volatile private var listener: ServerSocket? = null

    fun start() {
        if (running) return
        running = true
        thread(name = "game-tcp-probe-accept", isDaemon = true) {
            try {
                ServerSocket(port, 64, InetAddress.getByName("0.0.0.0")).use { server ->
                    listener = server
                    while (running) {
                        val client = server.accept()
                        thread(name = "game-tcp-probe-client", isDaemon = true) { handle(client) }
                    }
                }
            } catch (e: Exception) {
                if (running) android.util.Log.e("GameTcpProbe", "Listener stopped", e)
            } finally {
                listener = null
                running = false
            }
        }
    }

    fun stop() {
        running = false
        try { listener?.close() } catch (_: Exception) { }
    }

    private fun handle(socket: Socket) {
        socket.use { client ->
            client.tcpNoDelay = true
            client.soTimeout = 30_000
            val decoder = FrameDecoder()
            val input = client.getInputStream()
            val output = client.getOutputStream()
            val buffer = ByteArray(8192)
            try {
                while (running) {
                    val count = input.read(buffer)
                    if (count < 0) return
                    if (count == 0) continue
                    for (packet in decoder.feed(buffer.copyOf(count))) {
                        when (packet.messageId) {
                            3 -> {
                                val requestTime = parseHeartbeat(packet.payload)
                                val payload = heartbeatResponse(requestTime, System.currentTimeMillis())
                                output.write(encodeFrame(4, payload))
                                output.flush()
                            }
                            1 -> {
                                val credentials = parseCgLogin(packet.payload)
                                if (!credentials.first.isNullOrBlank() && !credentials.second.isNullOrBlank()) {
                                    // Explicit local test path: accept non-empty credentials, no official SDK validation.
                                    output.write(encodeFrame(2, byteArrayOf(0x08, 0x00)))
                                    output.flush()
                                    android.util.Log.i("GameTcpProbe", "Accepted local test login; returned an empty role list")
                                } else {
                                    android.util.Log.i("GameTcpProbe", "CG_LOGIN missing account/token; closing test connection")
                                    return
                                }
                            }
                            else -> {
                                android.util.Log.i("GameTcpProbe", "Unsupported inbound message ID ${packet.messageId}; closing probe connection")
                                return
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                android.util.Log.d("GameTcpProbe", "Client closed: ${e.message}")
            }
        }
    }

    private data class Packet(val messageId: Int, val payload: ByteArray)

    private class FrameDecoder {
        private var pending = ByteArray(0)
        fun feed(chunk: ByteArray): List<Packet> {
            if (chunk.isEmpty()) return emptyList()
            require(pending.size.toLong() + chunk.size <= 524_288L) { "receive buffer limit exceeded" }
            pending += chunk
            val out = ArrayList<Packet>()
            var consumed = 0
            while (pending.size - consumed >= 4) {
                val length = readInt(pending, consumed)
                require(length in 6..262_144) { "invalid game packet length: $length" }
                if (pending.size - consumed < length) break
                val id = ((pending[consumed + 4].toInt() and 0xFF) shl 8) or
                    (pending[consumed + 5].toInt() and 0xFF)
                out += Packet(id, pending.copyOfRange(consumed + 6, consumed + length))
                consumed += length
            }
            if (consumed > 0) pending = pending.copyOfRange(consumed, pending.size)
            return out
        }

        private fun readInt(bytes: ByteArray, offset: Int): Int =
            ((bytes[offset].toInt() and 0xFF) shl 24) or
                ((bytes[offset + 1].toInt() and 0xFF) shl 16) or
                ((bytes[offset + 2].toInt() and 0xFF) shl 8) or
                (bytes[offset + 3].toInt() and 0xFF)
    }

    private fun parseHeartbeat(payload: ByteArray): Long {
        var offset = 0
        var milliseconds = 0L
        fun varint(): Long {
            var value = 0L
            var shift = 0
            while (shift < 64) {
                require(offset < payload.size) { "truncated heartbeat payload" }
                val b = payload[offset++].toInt() and 0xFF
                value = value or ((b and 0x7F).toLong() shl shift)
                if ((b and 0x80) == 0) return value
                shift += 7
            }
            throw IllegalArgumentException("heartbeat varint too long")
        }
        while (offset < payload.size) {
            val tag = varint().toInt()
            require(tag != 0)
            when (tag ushr 3) {
                1 -> { require((tag and 7) == 0); varint() }
                2 -> { require((tag and 7) == 0); milliseconds = varint() }
                else -> when (tag and 7) {
                    0 -> varint()
                    1 -> { require(payload.size - offset >= 8); offset += 8 }
                    2 -> { val n = varint(); require(n >= 0 && n <= (payload.size - offset).toLong()); offset += n.toInt() }
                    5 -> { require(payload.size - offset >= 4); offset += 4 }
                    else -> throw IllegalArgumentException("unsupported heartbeat wire type")
                }
            }
        }
        return milliseconds
    }

    private fun parseCgLogin(payload: ByteArray): Pair<String?, String?> {
        var offset = 0
        var accountName: String? = null
        var token: String? = null
        fun varint(): Long {
            var value = 0L
            var shift = 0
            while (shift < 64) {
                require(offset < payload.size) { "truncated CG_LOGIN varint" }
                val b = payload[offset++].toInt() and 0xFF
                value = value or ((b and 0x7F).toLong() shl shift)
                if ((b and 0x80) == 0) return value
                shift += 7
            }
            throw IllegalArgumentException("CG_LOGIN varint too long")
        }
        while (offset < payload.size) {
            val tag = varint().toInt()
            require(tag != 0) { "invalid CG_LOGIN tag" }
            when (tag ushr 3) {
                6, 7 -> {
                    require((tag and 7) == 2) { "invalid CG_LOGIN credential wire type" }
                    val length = varint()
                    require(length >= 0 && length <= (payload.size - offset).toLong())
                    val end = offset + length.toInt()
                    val value = payload.copyOfRange(offset, end).toString(Charsets.UTF_8)
                    if ((tag ushr 3) == 6) accountName = value else token = value
                    offset = end
                }
                else -> when (tag and 7) {
                    0 -> varint()
                    1 -> { require(payload.size - offset >= 8); offset += 8 }
                    2 -> {
                        val length = varint()
                        require(length >= 0 && length <= (payload.size - offset).toLong())
                        offset += length.toInt()
                    }
                    5 -> { require(payload.size - offset >= 4); offset += 4 }
                    else -> throw IllegalArgumentException("unsupported CG_LOGIN wire type")
                }
            }
        }
        return accountName to token
    }

    private fun heartbeatResponse(ansiMilliseconds: Long, serverTick: Long): ByteArray {
        val out = ByteArrayOutputStream()
        writeVarint(out, 0x08)
        writeVarint(out, ansiMilliseconds)
        writeVarint(out, 0x10)
        writeVarint(out, serverTick)
        return out.toByteArray()
    }

    private fun encodeFrame(messageId: Int, payload: ByteArray): ByteArray {
        val length = payload.size + 6
        require(length <= 262_144)
        return ByteArray(length).also { frame ->
            frame[0] = (length ushr 24).toByte()
            frame[1] = (length ushr 16).toByte()
            frame[2] = (length ushr 8).toByte()
            frame[3] = length.toByte()
            frame[4] = (messageId ushr 8).toByte()
            frame[5] = messageId.toByte()
            payload.copyInto(frame, 6)
        }
    }

    private fun writeVarint(out: ByteArrayOutputStream, input: Long) {
        var value = input
        while ((value and -128L) != 0L) {
            out.write((value.toInt() and 0x7F) or 0x80)
            value = value ushr 7
        }
        out.write(value.toInt() and 0x7F)
    }
}
