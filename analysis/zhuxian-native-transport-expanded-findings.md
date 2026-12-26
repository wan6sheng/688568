# Expanded ARM64 disassembly: transport and scene parser findings

Target: `laohu_Android_ZS_2_1198_0_202611111506_zx_4.7.37_30_signed.apk`
APK SHA-256: `4a3c83b11023d94032991f22af15d3aa84768156d221c68a82864a3a29e83a8f`

Source: [Actions run 51907106667](https://github.com/wan6sheng/688568/actions/runs/51907106667), artifact `zhuxian-native-transport-analysis`.

## Confirmed in the disassembly

1. The expanded ARM64 disassembly completed successfully. It contains non-empty files for the packet send path, receive-dispatch helper range, and the scene packet parser routines.
2. `ProtoPacket.SendPacket()` at RVA `0x5496870` transfers control to helper RVA `0x51b8cfc`.
3. At `0x51b8cfc`, the helper reads object members at offsets `+0x10`, `+0x18`, and `+0x20`; it then calls a further helper at RVA `0x734803c`. The argument setup includes a 32-bit value loaded from object offset `+0x18` and a buffer/descriptor assembled on the stack. This is a useful narrowed call chain, but does not yet prove that `+0x18` is a packet length or identify the final socket API.
4. The receive-side helper range at `0x51c12c0` receives a 32-bit message identifier in `w1`, and calls helper RVA `0x735d51c` before forwarding stream/buffer state. This is consistent with a message-aware receive/dispatch path.
5. The scene parser routines call common helpers at RVAs including `0x58f9508`, `0x58fa670`, `0x58f9d18`, and `0x58f9e48`. The repeated pattern is consistent with generated field parsing, but field numbers and wire types have not yet been mapped from these helper implementations.

## Not confirmed

- No direct evidence yet identifies the final `send`/`recv` or socket-connect call in this chain.
- The transport framing, byte order, length encoding, encryption, and compression are not established.
- The protobuf field numbers/wire types for scene payloads are not yet established.
- The four-byte prefix and port 17890 remain specific to the separately identified GM bridge and are not evidence for the game transport.

## Next step

Workflow commit `a3587a6b293156d5bde64609ac10cce4ec742570` adds disassembly for the send delegate target `0x734803c`, receive helper `0x735d51c`, stream helper `0x7359a74`, and four common scene parsing helpers. Results must be inspected before making protocol claims.

Status: transport call chain narrowed; original-client-compatible private server is not yet demonstrated.
