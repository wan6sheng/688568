# Zhuxian native endpoint-to-connect trace — round 72

Target: the supplied Android client APK, ARM64 `libil2cpp.so`. This report records static disassembly findings only; it does not claim a live connection or a complete endpoint data-flow proof.

## Confirmed observations

1. The recovered server-list parser and field-conversion paths are present in the IL2CPP image. The round-72 artifact includes `LoginData.server-list-line-parsers.asm`, `LoginData.server-list-init-expanded.asm`, `ServerList.field-conversion.callers.txt`, and `round72-serverlist-field-conversion.asm`. Their presence establishes parser/conversion code paths, but the examined cross-references do not establish that a particular parsed host/port pair is the value consumed by the game socket connection.
2. A call site at RVA `0x4958c84` invokes the recovered `Game.SocketAPI.Connect` target (`0x552ce7c`). Immediately before the call, registers are populated from an object at `x19+0x10`, a value held in `x20`, and a 32-bit value loaded from `x19+0x90`; two trailing arguments are zero. The object members and register values cannot safely be named host, port, or socket handle from this slice alone.
3. The address-conversion helper at RVA `0x7d6201c` branches on address representation and copies either 4 bytes or 16 bytes into an output buffer. This is consistent with IPv4/IPv6 address conversion, but it does not prove the upstream source of the address.
4. Endpoint capture/dispatch callers at `0x41bf644` and `0x41c0eb0` branch to `0x46f98e4` with callback/context-like arguments. Other handoff and alternate-caller paths are present, but indirect calls and shared state prevent a complete static reconstruction of the runtime values.
5. The round-72 analysis workflow completed successfully and uploaded artifact `17912560036` (`zhuxian-native-transport-analysis`).

## Not established

- No complete def-use chain connects a parsed server-list row's host and port to the arguments ultimately consumed by `Game.SocketAPI.Connect`.
- No authoritative live server endpoint or port is identified.
- No runtime packet capture or dynamic trace confirms the framing, endpoint, handshake, or authentication exchange end to end.
- These findings do not demonstrate that the current Kotlin test server can be selected by the stock client or that the client can enter a scene.

## Next evidence needed

Trace the endpoint object construction and its field writes through the indirect callback/delegate dispatch into the `0x4958c84` call, including the concrete source of the `x20` argument and the value stored at `x19+0x90`. A controlled runtime trace against an authorized test endpoint would be the strongest confirmation.
