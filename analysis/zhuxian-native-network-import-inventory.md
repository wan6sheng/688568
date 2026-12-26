# Zhuxian IL2CPP native network import inventory

Target: exact ARM64 `libil2cpp.so` extracted from APK SHA-256 `4a3c83b11023d94032991f22af15d3aa84768156d221c68a82864a3a29e83a8f`.

Source workflow: https://github.com/wan6sheng/688568/actions/runs/51907611756

## Confirmed imported libc APIs

The ELF dynamic symbol table contains undefined imports from Android libc for:

- `socket`
- `connect`
- `getaddrinfo`
- `send`, `sendmsg`
- `recvfrom`, `recvmsg`
- `shutdown`
- `read`, `write`
- `poll`, `select`, `fcntl`

Their dynamic PLT relocations are present in `.rela.plt`; for example the GOT/PLT relocation slots include:
- `socket`: `0x87783e8`
- `connect`: `0x8778400`
- `recvfrom`: `0x8778440`
- `send`: `0x8778448`
- `sendmsg`: `0x8778450`
- `recvmsg`: `0x8778458`

This proves the native library imports standard socket APIs. It does **not** prove that a particular game message path calls them: `libil2cpp.so` also contains Unity/Mono/.NET runtime code, so some imports may serve unrelated runtime networking or platform services.

## Additional exported native symbols

The dynamic symbol table also exports:
- `ReadZStream` at `0x82a3f54`, size 224 bytes.
- `WriteZStream` at `0x82a4034`, size 168 bytes.
- `CreateNLSocket` at `0x82a4138`, size 24 bytes.
- `ReadEvents` at `0x82a4150`, size 24 bytes.
- `CloseNLSocket` at `0x82a4168`, size 24 bytes.

The symbol names and presence are confirmed; their relationship to the game's Protobuf packet path is not yet established. The next workflow disassembles these exports and the PLT to continue call-chain analysis.

## Still unresolved

- Which code path owns the game connection versus SDK, Unity, and runtime connections.
- The concrete caller chain into `socket/connect/send/recv*`.
- TCP framing, length prefix, byte order, compression, encryption, and endpoint.
- Per-message Protobuf field numbers and complete login/scene protocol.

Do not infer a port or a game packet format from imported libc symbols alone.
