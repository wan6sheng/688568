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

## Recovered game packet codec (early implementation)

`GamePacketCodec` now implements the confirmed outer frame from the matching 2.1198.0 client:

- 4-byte big-endian total frame length (includes the 6-byte header)
- 2-byte big-endian message ID
- payload bytes
- IDs 1–4 bypass XOR; other IDs use a repeating XOR key

The stream decoder handles partial TCP reads and multiple coalesced frames. Unit tests cover header byte order, the XOR bypass range, repeating-key transformation, and partial-frame buffering.

**Key recovery update:** the matching APK's `XorCrypto` static-constructor and IL2CPP string-literal metadata establish the repeating 8-byte ASCII key `#{37348}` (`23 7B 33 37 33 34 38 7D`), and `GameProtocolCrypto` supplies a defensive copy to the codec. This supersedes the earlier unresolved-key note. The frame format and key are statically recovered, but this is still not proof that the original game client can log in: server-list selection/redirection, authentication semantics, complete role/scene state, and live original-client interoperability remain to be verified.

## Recovered login/heartbeat payload builders

`GameProtoMessages.kt` adds payload-only builders for `CG_LOGIN` (message ID 1), `XX_REQUEST_HEARTBEAT` (ID 3), and `XX_RESPONSE_HEARTBEAT` (ID 4). The CG_LOGIN field numbers/wire types are recovered from the client serializer; heartbeat field declarations are correlated with their IL2CPP metadata. Login response field tags 1–15 are documented separately in the repository analysis report.

The builders preserve optional-field presence (nullable values) and do not invent account tokens, server endpoints, or XOR keys. They are serialization/test scaffolding, not a working authentication implementation.

## Partial login-response decoder

`GcLoginRetDecoder` now parses the first 15 recovered `GC_LOGIN_RET` fields: result/error values and initial role GUID/name/profession/level/sex/appearance lists. Unknown later fields are skipped so the parser can tolerate additional server fields. This is intentionally a partial decoder; later world/scene fields are not yet modeled.

## Optional original-protocol TCP probe

Set `GAME_TCP_PORT=<port>` when starting the service to enable a separate TCP listener alongside the WebSocket prototype. The TCP listener uses the recovered six-byte game frame and can answer message ID 3 heartbeat requests with message ID 4 responses.

It deliberately closes connections on `CG_LOGIN` (message ID 1): account/token validation, server-side role data, and the full login response are not implemented. It is a protocol transport probe, not yet a compatible private server. The listening port is an operator-selected test port; it is not claimed to be the game's original production port.

## Recovered role request payloads

`RoleRequestMessages.kt` contains payload builders for `CG_CREATE_ROLE` (ID 23) and `CG_SELECT_ROLE` (ID 24), using tags recovered from their client serializers. These IDs are XOR-transformed by the game client; builders only create the Protobuf payload and cannot produce a client-usable frame until the runtime XOR key is recovered.

The same package now includes `RoleResponseDecoders` for the recovered `GC_SELECT_ROLE_RET` and `GC_CREATE_ROLE_RET` first-field schemas. These are parsers for response payloads; they do not implement server-side role creation, persistence, or game-world entry.

## Partial scene-entry decoder

`GcEnterSceneDecoder` parses the recovered `GC_ENTER_SCENE` fields, including scene identifiers, activation IDs, server ID, float coordinates, creation time and server version strings. The numeric message ID for this message and the later scene-ready acknowledgement still require confirmation; the decoder is not yet connected to an original-client login session.

`CgEnterSceneOk` also serializes the recovered `CG_ENTER_SCENE_OK` acknowledgement (message ID 33). The corresponding `GC_ENTER_SCENE` message ID 32 and its first 13 fields are now documented and partially decoded. IDs 32–33 are XOR-transformed, so these payload helpers still require the unresolved runtime key before they can be sent as original-client frames.

## Character/NPC spawn decoders

`SpawnPacketDecoders` now decodes the nested `_CHARBASEATTR` object and the first 15 `GC_CREATE_PLAYER` fields plus all seven `GC_CREATE_NPC` fields. It exposes server/data IDs, names, positions, facing, movement speed, level and HP/MP for initial world-entity reconstruction. The later player appearance/VIP/team fields are not fully modeled yet.

## Recovered server-list parser

`GameServerListParser` reads the seven-column tab-delimited primary server record and the separate IPv6 record keyed by `serverIndex`. This is the client's configuration format, not the game-world packet protocol. It can be used to prepare a private test server entry once the client-side local/remote list source is redirected.

## CG_LOGIN packet decoder

`CgLoginDecoder` parses the 17 known fields of inbound message ID 1 using the field numbers and wire types recovered from the target client's `CG_LOGIN.Serialize` method. It exposes the account name and token only to the caller; server logging must never print token contents. This is schema support, not official authentication or an implementation of the account-validation service.

## Role creation and selection message codecs

The latest recovered role schema adds:

- `CG_CREATE_ROLE` (23): 12 fields, including name, sex, profession, appearance presets and optional activation/story metadata.
- `CG_SELECT_ROLE` (24): role GUID plus optional client metadata.
- `GC_SELECT_ROLE_RET` (25): result, player GUID and freeze metadata.
- `GC_CREATE_ROLE_RET` (26): create result, role identity/appearance and creation timestamp.

Kotlin models, decoders and response payload builders are in `GameRoleMessages.kt`; unit tests cover the recovered tags. This is not yet a complete login/role service: the login response's complete role-list schema, persistence, world bootstrap and encrypted message IDs remain outstanding.

## Recovered XOR key

The 2.1198.0 client key is now confirmed as ASCII `#{37348}` (8 bytes). `GamePacketCodec` and `GamePacketStreamDecoder` use this key by default for message IDs above 4, while IDs 1–4 remain unencrypted. See `analysis/zhuxian-xor-key-confirmed.md` for the static evidence chain.

## Local test-login prototype

The TCP server can be started with `GAME_TCP_ALLOW_TEST_LOGIN=true`. In that explicit test mode it accepts a non-empty account name/token in `CG_LOGIN` and replies with `GC_LOGIN_RET(result=0)` plus any in-memory roles. It handles `CG_CREATE_ROLE`/`GC_CREATE_ROLE_RET` and `CG_SELECT_ROLE`/`GC_SELECT_ROLE_RET`; roles are stored in memory and are lost when the server restarts. This is not official SDK authentication and does not validate subscriptions or payments. Scene entry, world bootstrap and gameplay are not implemented yet.
