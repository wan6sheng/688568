package com.project666.server

import java.net.ServerSocket
import java.net.Socket
import kotlin.concurrent.thread

/**
 * Original-protocol TCP test server. It implements framing, heartbeat and an
 * explicitly opt-in local test login that returns an empty role list. It does
 * not validate official SDK tokens or implement role creation/gameplay yet.
 */
class GameTcpServer(\n    private val port: Int,\n    private val bindHost: String = "0.0.0.0",\n    private val allowLocalTestLogin: Boolean = System.getenv("GAME_TCP_ALLOW_TEST_LOGIN") == "true"\n) {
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
                                    output.write(GamePacketCodec.encode(2, GcLoginRetPayload().toPayload()))
                                    output.flush()
                                    System.out.println("Accepted local test login for account ${credentials.accountName}")
                                } else {
                                    System.err.println("Game TCP test login disabled or missing account/token; closing connection")
                                    return
                                }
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
