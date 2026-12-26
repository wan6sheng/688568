# Zhuxian APK transport-symbol triage

Target: same APK and Il2CppDumper output documented in `zhuxian-recovered-packet-schema.md`.

## Confirmed app-defined TCP client symbol

A full text scan of `il2cpp/dump.cs` found one app-defined class with its own `TcpClient` and `NetworkStream` fields:

- Class: `GmHttpServer` (TypeDefIndex 11718)
- Fields: `TcpClient _client`, `NetworkStream _stream`, connect thread, command queue, ping timestamp.
- Methods: `ConnectLoop`, `TryConnect(host, port)`, `SendHello`, `ReceiveLoop`, `DrainFrames`, `HandlePayload`, `SendFrame`, `TryReadLength`, `SetBridgeAddress`.
- Constants: `PrefixBytes = 4`, `MaxPayloadBytes = 1048576`, `DefaultBridgePort = 17890`, reconnect and ping intervals.
- Stored configuration keys: `gm_bridge_host` and `gm_bridge_port`.

### Important interpretation

This is explicitly named `GmHttpServer`, uses a command queue and JSON-like payload handlers, and has GM bridge configuration keys. It is **not evidence of the main MMORPG game transport**. In particular, the four-byte prefix and port 17890 belong to this GM bridge class and must not be reused as the game's packet framing or game port.

The remaining `TcpClient` / `NetworkStream` matches in the dump are framework implementation types and async wrappers, not additional clearly identified game-owned transport classes.

## Current transport conclusion

- Confirmed: game payload packet IDs and protobuf field declarations are available.
- Confirmed: a separate GM bridge TCP client exists in the app.
- Not confirmed: the main game-world socket class, game host/port, frame header, length encoding, encryption, or compression.
- Not confirmed: that the GM bridge is enabled or reachable in the production client.

## Next analysis target

Trace the call sites for `ProtoPacket.SendPacket()` and `PacketDispatcher.ReceivePacket()` through IL2CPP native code and identify the network manager that owns the actual game connection. Use their native RVAs from `dump.cs` as starting points in a native disassembler. Do not treat the GM bridge framing as game protocol evidence.
