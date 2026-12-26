package com.project666.server

import java.net.ServerSocket
import java.net.Socket
import kotlin.concurrent.thread

/**
 * Minimal original-protocol TCP probe. It implements framing and heartbeat
 * response only. Login is deliberately not accepted until authentication,
 * account state and role-list semantics are implemented.
 */
class GameTcpServer(private val port: Int, private val bindHost: String = "0.0.0.0") {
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
                                // Do not fabricate a successful login or a third-party token check.
                                System.err.println("Game TCP probe: CG_LOGIN received; auth is not implemented, closing test connection")
                                return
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
