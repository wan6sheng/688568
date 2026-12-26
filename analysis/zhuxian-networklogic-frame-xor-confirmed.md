# Zhuxian 2.1198.0 — confirmed NetworkLogic frame and XOR rules

Target APK SHA-256: `4a3c83b11023d94032991f22af15d3aa84768156d221c68a82864a3a29e83a8f`.

Sources: matching ARM64 `libil2cpp.so` disassembly from Actions run 20 and CLR declarations in the matching Il2CppDumper `dump.cs`.

## Confirmed packet frame

The game-owned `NetworkLogic` class declares:

- `PACKET_MESSAGEID_SIZE = 2`
- `PACKET_LEN_SIZE = 4`
- `PACKET_SIZE_MAX = 262144`
- `STREAM_SIZE_MAX = 524288`

Its send and receive implementations confirm the following frame:

| Offset | Size | Meaning |
|---:|---:|---|
| 0 | 4 bytes | Total packet length, including this 4-byte length and the 2-byte message ID |
| 4 | 2 bytes | Message ID |
| 6 | variable | Protobuf payload |

**Length calculation:** sender computes `payload.Length + 6`; receiver computes `packetLength - 6` for the payload size. Therefore the length value includes the six-byte header, not just the payload.

**Byte order:** sender applies `IPAddress.HostToNetworkOrder(int)` to the length and `IPAddress.HostToNetworkOrder(short)` to the message ID before converting them to byte arrays. Receiver performs `BitConverter.ToInt32/ToInt16` and then `IPAddress.NetworkToHostOrder`. This confirms network byte order (big-endian) for both header fields.

## Confirmed XOR rule

The `NetworkLogic.SendPacket` path checks `IsCryptoPacket(messageID)`; when true, it calls `XorCrypto.XorEncrypt(payload, payloadLength)`. The receive `ProcessPacket` path performs the corresponding `XorCrypto.XorDecrypt` on the extracted payload before passing it to `PacketDispatcher.ReceivePacket`.

The recovered `IsCryptoPacket` logic returns false for message IDs 1, 2, 3, and 4, and true for other 16-bit IDs. Thus IDs 1–4 bypass the XOR transform; other IDs are XOR-transformed by this network layer.

The recovered `XorCrypto._Xor` loop XORs each payload byte with a repeating key byte indexed by `i % s_KeySize`. The key array and key size are stored in static fields `s_Key` and `s_KeySize`. The actual runtime key bytes and the code path that initializes them are not yet recovered; do not substitute a guessed key.

## Confirmed transport path

- `NetworkLogic.ProcessOutput` sends queued bytes through game-owned `SocketAPI.Send(byte[], offset, len)`, looping to handle partial sends.
- `NetworkLogic.ProcessInput` checks `SocketAPI.PollRead()`, then calls `SocketAPI.Recv` with a maximum request of `0x40000` (262,144) bytes.
- `NetworkLogic.ProcessPacket` parses the 4-byte length, then the 2-byte message ID, extracts `length - 6` payload bytes, applies the ID-dependent XOR rule, and calls `PacketDispatcher.ReceivePacket(messageID, packetStream)`.
- The game-owned `SocketAPI` has explicit `Connect(ip, port)`, `Send`, `Recv`, `PollRead`, and `PollWrite` methods.

## Engineering consequences

A Kotlin implementation can now safely implement the outer frame codec with:
1. a 4-byte big-endian total length;
2. a 2-byte big-endian message ID;
3. a payload whose XOR transform is selected by message ID;
4. a decoder that buffers partial TCP reads and emits a packet only when the declared total length is available.

Do not claim full client compatibility yet. The following remain open:
- runtime XOR key initialization / exact key bytes;
- actual game server IP and port selection;
- protobuf field numbers and wire types for each payload;
- login/token verification and server-side response semantics;
- required login-to-scene packet order and all mandatory scene bootstrap messages.

The previously built Ktor WebSocket room prototype is still not an original-client-compatible server. This report establishes the game's outer TCP packet structure, not the full game server.

## Additional XOR key initialization finding (run 21)

The `XorCrypto` static constructor does not embed a literal byte array at the XOR loop. It obtains an ASCII `Encoding`, reads a string from another static field (global static-storage address `0x8711a50` in this build), converts that string with `Encoding.ASCII.GetBytes`, stores the resulting byte array in `s_Key`, and stores the array length in `s_KeySize`.

This confirms that the repeating XOR key is an ASCII string sourced from another game static field. The source field's owning type, its runtime value, and the initialization path/value are still unresolved. Do not treat the static-storage address as a usable key or hardcode a guessed string.
