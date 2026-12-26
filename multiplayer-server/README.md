# Project666 Multiplayer Server (prototype)

A standalone Kotlin/JVM WebSocket server for testing multiplayer transport between clients.

## Build and run
- Java 17+
- Build: `gradle --no-daemon installDist`
- Run: `PORT=8080 ./build/install/Project666MultiplayerServer/bin/Project666MultiplayerServer`
- Health: `GET /health`
- WebSocket: `ws://HOST:8080/ws`

## WebSocket messages
Send JSON text frames:
- Join: `{"type":"join","name":"Alice","room":"lobby"}`
- Move: `{"type":"move","x":1.0,"y":0.0,"z":2.0}`
- Chat: `{"type":"chat","text":"hello"}`
- Keepalive: `{"type":"ping"}`

The server responds with welcome, player_joined, player_moved, player_left, chat and pong messages. Rooms are isolated from each other.

## Important scope
This is a generic multiplayer networking prototype, not a recreation of the game's proprietary server. It has in-memory sessions only (state resets on restart), no account system, no persistence, no authoritative combat/inventory/economy, and no original-client protocol compatibility yet. Do not expose it publicly as-is: add TLS termination, authentication, rate limits, input validation, persistence and operational monitoring first. The game client must be adapted to this documented test protocol before it can connect.
