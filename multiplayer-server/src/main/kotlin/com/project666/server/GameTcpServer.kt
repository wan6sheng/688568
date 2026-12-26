package com.project666.server

import java.net.ServerSocket
import java.net.Socket
import kotlin.concurrent.thread
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicLong

/**
 * Original-protocol TCP test server. It implements framing, heartbeat and an
 * explicitly opt-in local test login, in-memory role creation/listing and role selection.
 * It does not validate official SDK tokens or implement scene/gameplay yet.
 */
class GameTcpServer(
    private val port: Int,
    private val bindHost: String = "0.0.0.0",
    private val allowLocalTestLogin: Boolean = System.getenv("GAME_TCP_ALLOW_TEST_LOGIN") == "true"
) {
    private val accounts = ConcurrentHashMap<String, CopyOnWriteArrayList<LocalTestRole>>()
    private val roleIds = AtomicLong(System.currentTimeMillis() shl 12)

    fun start() {
        require(port in 1..65535) { "GAME_TCP_PORT must be between 1 and 65535" }
        thread(name = "project666-game-tcp-accept", isDaemon = true) {
            try {
                ServerSocket(port, 64, java.net.InetAddress.getByName(bindHost)).use { listener ->
                    println("Game TCP probe listening on $bindHost:$port")
                    while (!listener.isClosed) {
                        val client = listener.accept()
                        thread(name = "project666-game-tcp-client", isDaemon = true) {
                            handle(client)
                        }
                    }
                }
            } catch (e: Exception) {
                System.err.println("Game TCP probe stopped: ${e.message}")
            }
        }
    }

    private fun handle(socket: Socket) {
        socket.use { client ->
            client.tcpNoDelay = true
            client.soTimeout = 30_000
            val decoder = GamePacketStreamDecoder()
            val input = client.getInputStream()
            val output = client.getOutputStream()
            val buffer = ByteArray(8192)
            var loggedInAccount: String? = null
            try {
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) return
                    if (count == 0) continue
                    val packets = decoder.feed(buffer.copyOf(count))
                    for (packet in packets) {
                        when (packet.messageId) {
                            3 -> {
                                val request = XxRequestHeartbeatDecoder.decode(packet.payload)
                                val response = XxResponseHeartbeat(
                                    ansiMillisecondsTime = request.ansiMillisecondsTime ?: 0L,
                                    tickMillisecondsTime = System.currentTimeMillis()
                                ).toPayload()
                                output.write(GamePacketCodec.encode(4, response))
                                output.flush()
                            }
                            1 -> {
                                val credentials = CgLoginDecoder.decode(packet.payload)
                                if (allowLocalTestLogin &&
                                    !credentials.accountName.isNullOrBlank() &&
                                    !credentials.token.isNullOrBlank()
                                ) {
                                    // This is a local test account path, not official SDK/token validation.
                                    loggedInAccount = credentials.accountName
                                    val roles = accounts.computeIfAbsent(loggedInAccount!!) { CopyOnWriteArrayList() }
                                    output.write(GamePacketCodec.encode(2, GcLoginRetPayload(roles = roles).toPayload()))
                                    output.flush()
                                    System.out.println("Accepted local test login for account ${credentials.accountName}; roles=${roles.size}")
                                } else {
                                    System.err.println("Game TCP test login disabled or missing account/token; closing connection")
                                    return
                                }
                            }
                            23 -> {
                                val account = loggedInAccount ?: return
                                val request = CgCreateRoleDecoder.decode(packet.payload)
                                val name = request.name?.trim().orEmpty()
                                if (name.isEmpty() || request.sex == null || request.profession == null) {
                                    System.err.println("CG_CREATE_ROLE missing required name/sex/profession")
                                    return
                                }
                                val roles = accounts.computeIfAbsent(account) { CopyOnWriteArrayList() }
                                if (roles.size >= 4 || roles.any { it.name.equals(name, ignoreCase = true) }) {
                                    System.err.println("CG_CREATE_ROLE rejected by local test role constraints")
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
                                System.out.println("Created local test role '" + role.name + "' guid=" + role.guid)
                            }
                            24 -> {
                                val account = loggedInAccount ?: return
                                val request = CgSelectRoleDecoder.decode(packet.payload)
                                val role = accounts[account]?.firstOrNull { it.guid == request.roleGuid } ?: return
                                output.write(GamePacketCodec.encode(25, GcSelectRoleRetPayload(playerGuid = role.guid).toPayload()))
                                output.flush()
                                System.out.println("Selected local test role '" + role.name + "' guid=" + role.guid)
                            }
                            else -> {
                                System.err.println("Game TCP probe: unsupported inbound message ID ${packet.messageId}; closing test connection")
                                return
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                System.err.println("Game TCP probe client closed: ${e.message}")
            }
        }
    }
}
