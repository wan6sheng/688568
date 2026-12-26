package com.project666.offlineserver

import android.util.Log
import com.project666.offlineserver.protocol.CgCreateRoleDecoder
import com.project666.offlineserver.protocol.CgLoginDecoder
import com.project666.offlineserver.protocol.CgSelectRoleDecoder
import com.project666.offlineserver.protocol.GamePacketCodec
import com.project666.offlineserver.protocol.GamePacketStreamDecoder
import com.project666.offlineserver.protocol.GameProtoWriter
import com.project666.offlineserver.protocol.GcCreateRoleRetPayload
import com.project666.offlineserver.protocol.GcLoginRetPayload
import com.project666.offlineserver.protocol.GcSelectRoleRetPayload
import com.project666.offlineserver.protocol.LocalTestRole
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicLong
import kotlin.concurrent.thread

/**
 * Android-hosted local game-protocol test server.
 * Supports heartbeat, local test login, in-memory role create/list/select.
 * Scene bootstrap and world gameplay are deliberately not faked.
 */
class GameTcpProbe(private val port: Int = 18081) {
    @Volatile private var running = false
    @Volatile private var listener: ServerSocket? = null
    private val accounts = ConcurrentHashMap<String, CopyOnWriteArrayList<LocalTestRole>>()
    private val roleIds = AtomicLong(System.currentTimeMillis() shl 12)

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
                if (running) Log.e("GameTcpProbe", "Listener stopped", e)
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
            val decoder = GamePacketStreamDecoder()
            val input = client.getInputStream()
            val output = client.getOutputStream()
            val buffer = ByteArray(8192)
            var accountName: String? = null
            try {
                while (running) {
                    val count = input.read(buffer)
                    if (count < 0) return
                    if (count == 0) continue
                    for (packet in decoder.feed(buffer.copyOf(count))) {
                        when (packet.messageId) {
                            1 -> {
                                val login = CgLoginDecoder.decode(packet.payload)
                                val name = login.accountName?.trim().orEmpty()
                                if (name.isEmpty() || login.token.isNullOrBlank()) {
                                    Log.i("GameTcpProbe", "CG_LOGIN missing account/token; closing test connection")
                                    return
                                }
                                accountName = name
                                val roles = accounts.computeIfAbsent(name) { CopyOnWriteArrayList() }
                                output.write(GamePacketCodec.encode(2, GcLoginRetPayload(roles = roles).toPayload()))
                                output.flush()
                                Log.i("GameTcpProbe", "Accepted local test login; roleCount=${roles.size}")
                            }
                            3 -> {
                                val requestTime = parseHeartbeat(packet.payload)
                                val payload = heartbeatResponse(requestTime, System.currentTimeMillis())
                                output.write(GamePacketCodec.encode(4, payload))
                                output.flush()
                            }
                            23 -> {
                                val account = accountName ?: return
                                val request = CgCreateRoleDecoder.decode(packet.payload)
                                val name = request.name?.trim().orEmpty()
                                if (name.isEmpty() || request.sex == null || request.profession == null) {
                                    Log.i("GameTcpProbe", "CG_CREATE_ROLE missing required fields")
                                    return
                                }
                                val roles = accounts.computeIfAbsent(account) { CopyOnWriteArrayList() }
                                if (roles.size >= 4 || roles.any { it.name.equals(name, ignoreCase = true) }) {
                                    Log.i("GameTcpProbe", "CG_CREATE_ROLE rejected by local test constraints")
                                    return
                                }
                                val role = LocalTestRole(
                                    guid = roleIds.incrementAndGet(),
                                    name = name,
                                    sex = request.sex,
                                    profession = request.profession,
                                    hairVisual = request.defaultHairVisual ?: 0,
                                    faceVisual = request.defaultFaceVisual ?: 0,
                                    bodyVisual = request.defaultBodyVisual ?: 0
                                )
                                roles += role
                                output.write(GamePacketCodec.encode(26, GcCreateRoleRetPayload(role).toPayload()))
                                output.flush()
                                Log.i("GameTcpProbe", "Created local role guid=${role.guid}")
                            }
                            24 -> {
                                val account = accountName ?: return
                                val request = CgSelectRoleDecoder.decode(packet.payload)
                                val role = accounts[account]?.firstOrNull { it.guid == request.roleGuid } ?: return
                                output.write(GamePacketCodec.encode(25, GcSelectRoleRetPayload(playerGuid = role.guid).toPayload()))
                                output.flush()
                                Log.i("GameTcpProbe", "Selected local role guid=${role.guid}; scene bootstrap pending")
                            }
                            else -> {
                                Log.i("GameTcpProbe", "Unsupported inbound message ID ${packet.messageId}; scene/gameplay not implemented")
                                return
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                Log.d("GameTcpProbe", "Client closed: ${e.message}")
            }
        }
    }

    private fun parseHeartbeat(payload: ByteArray): Long {
        val r = com.project666.offlineserver.protocol.GameProtoReader(payload)
        var timestamp = 0L
        while (!r.done()) {
            val tag = r.varint().toInt()
            when (tag ushr 3) {
                1 -> { r.expect(tag, 0); r.varint() }
                2 -> { r.expect(tag, 0); timestamp = r.varint() }
                else -> r.skip(tag and 7)
            }
        }
        return timestamp
    }

    private fun heartbeatResponse(clientTime: Long, serverTime: Long): ByteArray =
        GameProtoWriter().also {
            it.uint64(1, clientTime)
            it.uint64(2, serverTime)
        }.toByteArray()
}
