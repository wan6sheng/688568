# Zhuxian native transport run 13 findings

Target: ARM64 `libil2cpp.so` extracted from the APK whose SHA-256 is recorded in the workflow artifacts. This report records static findings only.

## Confirmed in this pass

1. The targeted disassembly contains direct AArch64 branch-and-link calls to imported networking functions at the following addresses:

| Call-site RVA | Imported API |
|---|---|
| `0x82a9d98` | `select` |
| `0x82e0d18` | `poll` |
| `0x82ec2f8` | `getaddrinfo` |
| `0x82ec9e4` | `socket` |
| `0x82eca58` | `socket` |
| `0x82ecdb4` | `connect` |
| `0x82ecdf8` | `poll` |
| `0x82ed368` | `socket` |
| `0x82ed44c` | `recvfrom` |
| `0x82ed518` | `send` |
| `0x82ed60c` | `sendmsg` |
| `0x82ed72c` | `recvmsg` |
| `0x82ee648` | `socket` |

These prove that this native image contains direct call sites for these OS networking APIs. They do not, by themselves, prove that every call belongs to the game protocol rather than a runtime or auxiliary networking subsystem.

2. `ProtoPacket.SendPacket` (RVA `0x5496870`) resolves a transport/delegate object and tail-branches to helper `0x51b8cfc`. That helper constructs a stream/buffer descriptor, reads object members at offsets `+0x10`, `+0x18`, and `+0x20`, and invokes the lower transport target at `0x734803c`. This confirms the managed packet send path reaches an indirect transport callback. The object member semantics are not fully proven by this disassembly alone.

3. `PacketDispatcher.ReceivePacket` (RVA `0x548ae48`) passes the received message ID and packet data onward to `0x51c12c0`; the dispatcher then routes message IDs through a large switch/table. This is consistent with the recovered message-ID dispatch model.

4. The optional wrapper cross-reference output `native-socket-wrapper-xrefs.txt` is empty in this run. The workflow now correctly permits that optional file to be empty; the successful artifact was uploaded.

## Not established

- No server hostname, game port, TCP/UDP choice for the actual game session, packet outer framing, compression order, encryption keys/algorithm parameters, or authentication handshake has been proven here.
- The presence of `send`, `sendmsg`, `recvfrom`, and `recvmsg` imports/call sites does not identify which call path carries game packets.
- No field-number map for the recovered protobuf messages has been established in this pass.
- This does not establish that a third-party server can log in with the original client.

## Next reverse-engineering targets

1. Trace the indirect callback passed at `0x734803c` back to its concrete target and then to the socket send implementation.
2. Trace the corresponding receive callback from `0x735d51c`/stream read path to the socket receive implementation.
3. Identify the exact buffer construction and any framing/compression/encryption transform between protobuf serialization and OS send.
4. Only after those links are proven, implement a compatible Kotlin transport and begin with heartbeat/login response tests.
