package com.project666.server

import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.cio.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import io.ktor.websocket.*
import io.ktor.serialization.kotlinx.*
import kotlinx.serialization.json.*
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

private data class Player(
    val id: String,
    val name: String,
    val room: String,
    @Volatile var x: Double = 0.0,
    @Volatile var y: Double = 0.0,
    @Volatile var z: Double = 0.0,
    val socket: DefaultWebSocketServerSession
)

private val players = ConcurrentHashMap<String, Player>()
private val json = Json { ignoreUnknownKeys = true; isLenient = true }

fun main() {
    System.getenv("GAME_TCP_PORT")?.toIntOrNull()?.let { GameTcpServer(it).start() }
    val port = System.getenv("PORT")?.toIntOrNull() ?: 8080
    embeddedServer(CIO, host = "0.0.0.0", port = port) {
        install(WebSockets) {
            pingPeriod = java.time.Duration.ofSeconds(20)
            timeout = java.time.Duration.ofSeconds(40)
            maxFrameSize = 64 * 1024
            masking = false
        }
        routing {
            get("/health") {
                call.respondText("""{"ok":true,"service":"project666-multiplayer-prototype","playersOnline":${players.size}}""", io.ktor.http.ContentType.Application.Json)
            }
            get("/") {
                call.respondText("Project666 multiplayer prototype. WebSocket endpoint: /ws")
            }
            webSocket("/ws") {
                var player: Player? = null
                try {
                    for (frame in incoming) {
                        if (frame !is Frame.Text) continue
                        val msg = runCatching { json.parseToJsonElement(frame.readText()).jsonObject }.getOrNull()
                        if (msg == null) {
                            send("""{"type":"error","error":"invalid_json"}""")
                            continue
                        }
                        when (msg["type"]?.jsonPrimitive?.contentOrNull) {
                            "join" -> {
                                if (player != null) { send("""{"type":"error","error":"already_joined"}"""); continue }
                                val name = msg["name"]?.jsonPrimitive?.contentOrNull?.take(24)?.ifBlank { "Player" } ?: "Player"
                                val room = msg["room"]?.jsonPrimitive?.contentOrNull?.take(32)?.ifBlank { "lobby" } ?: "lobby"
                                val p = Player(UUID.randomUUID().toString(), name, room, socket = this)
                                players[p.id] = p
                                player = p
                                send(buildJsonObject {
                                    put("type", "welcome"); put("playerId", p.id); put("room", room)
                                    put("players", JsonArray(players.values.filter { it.room == room && it.id != p.id }.map { it.asJson() }))
                                }.toString())
                                broadcast(room, buildJsonObject { put("type","player_joined"); put("player",p.asJson()) }.toString(), except = p.id)
                            }
                            "move" -> {
                                val p = player
                                if (p == null) { send("""{"type":"error","error":"join_first"}"""); continue }
                                p.x = msg["x"]?.jsonPrimitive?.doubleOrNull?.coerceIn(-100000.0,100000.0) ?: p.x
                                p.y = msg["y"]?.jsonPrimitive?.doubleOrNull?.coerceIn(-100000.0,100000.0) ?: p.y
                                p.z = msg["z"]?.jsonPrimitive?.doubleOrNull?.coerceIn(-100000.0,100000.0) ?: p.z
                                broadcast(p.room, buildJsonObject { put("type","player_moved"); put("player",p.asJson()) }.toString(), except = p.id)
                            }
                            "chat" -> {
                                val p = player
                                if (p == null) { send("""{"type":"error","error":"join_first"}"""); continue }
                                val text = msg["text"]?.jsonPrimitive?.contentOrNull?.take(300).orEmpty()
                                if (text.isNotBlank()) broadcast(p.room, buildJsonObject {
                                    put("type","chat"); put("playerId",p.id); put("name",p.name); put("text",text)
                                }.toString())
                            }
                            "ping" -> send("""{"type":"pong"}""")
                            else -> send("""{"type":"error","error":"unknown_message_type"}""")
                        }
                    }
                } finally {
                    player?.let { p ->
                        players.remove(p.id)
                        broadcast(p.room, buildJsonObject { put("type","player_left"); put("playerId",p.id) }.toString(), except = p.id)
                    }
                }
            }
        }
    }.start(wait = true)
}

private fun Player.asJson() = buildJsonObject {
    put("id", id); put("name", name); put("x", x); put("y", y); put("z", z)
}

private suspend fun broadcast(room: String, payload: String, except: String? = null) {
    players.values.filter { it.room == room && it.id != except }.forEach { p ->
        runCatching { p.socket.send(Frame.Text(payload)) }
    }
}
