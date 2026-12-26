# Native networking call-site inventory — first direct-call pass

Target: `lib/arm64-v8a/libil2cpp.so` from the pinned APK SHA-256 `4a3c83b11023d94032991f22af15d3aa84768156d221c68a82864a3a29e83a8f`.

Evidence: [workflow run 51908190146](https://github.com/wan6sheng/688568/actions/runs/51908190146), artifact `zhuxian-native-transport-analysis`.

## Direct machine-code call sites found

A full disassembly grep found direct AArch64 `bl` calls to imported libc networking PLT entries at:

| Call-site RVA | Imported function |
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

This is stronger than merely finding imported symbols: these are actual direct call instructions in the IL2CPP binary. The densest group is in `0x82ec200–0x82ed800`, which is now the focus of the next disassembly pass.

## Scope and limits

The call sites prove that this binary contains native code paths which call libc address resolution, socket creation, connection, polling, and send/receive APIs. They do **not yet** prove that those paths carry this game's MMORPG packets; the binary also contains Unity/Mono runtime and platform compatibility code.

The next pass disassembles the surrounding functions and their callers to identify the owning subsystem, argument construction, socket type/protocol, and whether these paths are reachable from the game's packet send/receive pipeline. No endpoint, port, frame layout, or compression/encryption order is inferred yet.
