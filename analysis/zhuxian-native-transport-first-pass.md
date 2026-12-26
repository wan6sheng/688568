# Native transport disassembly: first-pass findings

Target APK SHA-256: `4a3c83b11023d94032991f22af15d3aa84768156d221c68a82864a3a29e83a8f`

Source artifact: GitHub Actions run [51906281253](https://github.com/wan6sheng/688568/actions/runs/51906281253), artifact `zhuxian-native-transport-analysis`.

## Confirmed from the disassembly

- The analyzed binary is the ARM64 `libil2cpp.so` extracted from the target APK. The successful run installed LLVM 21.1.8 and produced non-empty disassembly files.
- `PacketDispatcher.ReceivePacket(int, Stream)` begins at RVA `0x548ae48`. The function preserves the message ID in `w20`, the stream argument in `x19`, and branches through multiple range checks and jump tables. This is consistent with a large message-ID dispatcher, not a simple fixed two- or four-byte transport header parser.
- The dispatcher includes a broad switch region around IDs `0x4b4..0x4e1` and another around `0x591..0x59a`, plus additional ranges. These are numeric dispatch ranges; mapping every case to managed message classes still requires correlating jump-table targets with the IL2CPP metadata.
- `ProtoPacket.SendPacket()` begins at RVA `0x5496870`. The wrapper performs one-time initialization and then tail-branches to native helper RVA `0x51b8cfc` on its main send path. The helper is the next high-value target for determining actual framing and socket handoff.
- The outer `ProtoPacket.SendPacket` wrapper alone does not reveal the wire header, length prefix, encryption, compression, or socket API. Those are not yet confirmed.

## Important distinction

The four-byte length prefix and port 17890 previously found belong to the separate `GmHttpServer` bridge. They must not be attributed to the MMORPG game transport.

## Next analysis batch

The workflow was expanded in commit `36f549ec1e99c37af1dad2379a127b7aed67fbdb` to disassemble:
- the receive-dispatch tail target at `0x51c12c0`;
- the send helper at `0x51b8cfc`;
- the packet conversion helper at `0x59008f8`;
- scene serializers/deserializers for `GC_ENTER_SCENE`, `CG_ENTER_SCENE_OK`, `GC_CREATE_NPC`, and `GC_CREATE_PLAYER`.

The expanded run has not yet appeared in the Actions run list at the time this report was written. Therefore no results from those additional ranges are claimed here.

## Status

Confirmed: dispatcher RVA and broad switch/jump-table behavior; send wrapper RVA and helper handoff; successful non-empty first-pass disassembly.

To verify: actual socket connect/send/receive path; packet framing; protobuf field numbers; encryption/compression; login handshake; server-list protocol; complete scene bootstrap.
