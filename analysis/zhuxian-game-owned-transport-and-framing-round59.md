# Zhuxian game-owned transport and packet framing findings (round 59)

Target: the ARM64 `libil2cpp.so` extracted from the APK whose SHA-256 is
`4a3c83b11023d94032991f22af15d3aa84768156d221c68a82864a3a29e83a8f`.

Source artifact: GitHub Actions run 59, artifact `zhuxian-native-transport-analysis`
(ID `17899874265`, SHA-256 `3349655bea8e08f5b00ec3c51da7427bf1242b4e00a5c762afe17beb05ef5c65`).

## Confirmed from the binary

1. **The game has its own managed network stack.** Metadata strings identify
   `SocketAPI.Connect`, `SocketAPI.Send`, `SocketAPI.Recv`,
   `SocketAPI.PollRead`, `SocketAPI.PollWrite`, `NetworkLogic.SendPacket`,
   `NetworkLogic.ProcessOutput`, `NetworkLogic.ProcessInput`,
   `NetworkLogic.ProcessPacket`, `XorCrypto.XorEncrypt`, and
   `XorCrypto.XorDecrypt`. This is distinct from the generic Unity/Mono socket
   imports discussed in earlier reports.

2. **The receive parser uses a six-byte fixed header.** In
   `NetworkLogic.ProcessInput` (RVA region `0x4c5a2xx–0x4c5a58x`), it first
   waits for at least four bytes, copies/parses a 4-byte value, then reads a
   2-byte value at offset +4. It computes the remaining body length as
   `frame_length - 6`, reads the body from offset +6, and passes the body
   through `XorCrypto.XorDecrypt` before dispatching the 16-bit message ID to
   `PacketDispatcher.ReceivePacket` at `0x548ae48`.

   Therefore the confirmed structural shape is:
   `[4-byte length][2-byte message ID][encrypted payload]`.
   The precise length convention (whether it counts the header itself), integer
   byte order, and malformed-frame behavior still need a focused confirmation
   before implementing a compatible parser.

3. **The XOR routine is a repeating-key byte XOR.** The body of
   `XorCrypto.XorEncrypt` at `0x552d9b0` iterates across the input bytes,
   selects a key byte using a modulo operation against the key-array length,
   XORs that byte with the input byte, and writes the result in place.
   `XorCrypto.XorDecrypt` at `0x552da48` follows the same operation. The
   static key array is initialized through IL2CPP metadata/static-field
   machinery. The actual key bytes have NOT yet been recovered; the current
   metadata-index decoding attempt was out of range and must not be treated as
   a key result.

4. **Send and receive are connected to the game-owned network logic.**
   `NetworkLogic.SendPacket` calls the `ProtoPacket.SendPacket` path and
   uses a socket send delegate; the receive path parses the frame, decrypts
   the payload, and dispatches the message ID. The exact outbound header
   assembly and connection endpoint source remain under investigation.

## Not confirmed yet

- The exact server-list endpoint and its returned schema.
- The authoritative world-server host and port.
- The complete outbound framing and length semantics.
- The actual XOR key bytes and any key/session initialization dependency.
- Any compression layer or additional handshake before normal game packets.
- A successful original-client login, role selection, or scene entry against a
  self-hosted implementation.

## Next analysis

- Correctly decode the IL2CPP metadata-usage/string-literal indirection for the
  two `XorCrypto` static fields (indices seen in the cctor: `0xb756` and
  `0xb757`).
- Expand the input parser helpers to confirm byte order and length semantics.
- Trace `NetworkLogic.Connect` back to the server-list/role-selection data
  source and isolate the actual game-server endpoint.
- Recover outbound framing from `NetworkLogic.SendPacket` and compare it with
  the receive parser.

This report is static-analysis evidence only. It does not claim that a private
server is implemented or that the original client can connect to one.
