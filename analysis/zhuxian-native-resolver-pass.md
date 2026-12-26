# Zhuxian native stream/socket wrapper — resolver pass

Target binary: `lib/arm64-v8a/libil2cpp.so` from APK SHA-256 `4a3c83b11023d94032991f22af15d3aa84768156d221c68a82864a3a29e83a8f`.

Evidence: successful workflow run https://github.com/wan6sheng/688568/actions/runs/51907912682

## What the wrapper disassembly establishes

The exports `CreateNLSocket`, `ReadEvents`, and `CloseNLSocket` each:
1. Materialize a read-only string address in `x0`.
2. Call the shared resolver at RVA `0x833cdb8`.
3. Set `x1 = 0`.
4. Call a shared invoker at RVA `0x833bb28`.

This is a name-based dynamic dispatch pattern, not a direct call to libc socket functions at the wrapper entry points.

The resolver entry at `0x833cdb8` delegates into a shared resolver body at `0x833c558`, passing the name and a secondary lookup key. The resolver body is the next target for identifying the actual resolved library/symbol pair.

## Stream callback details

`ReadZStream` calls a callback at RVA `0x8352814`; `WriteZStream` calls one at `0x83562a0`. Both callback entries validate a stream context and dispatch through additional internal helper functions and state tables. The current extracted range does not expose a direct `bl socket@plt`, `bl connect@plt`, `bl send@plt`, or `bl recv*@plt` from these entry points.

The read and write wrappers use a 4096-byte staging buffer, but this is a buffering implementation detail and must not be mistaken for a packet size or frame length.

## Corrected artifact handling

The previous workflow accidentally used `llvm-objdump -s` over an address range in a way that dumped large ELF sections, inflating the artifact. The next workflow revision removes that dump and instead collects only matching symbol strings and targeted disassembly of the resolver core. The underlying APK and binary are unchanged.

## Current conclusion

**Confirmed:** dynamic name-based wrapper dispatch; separate read/write callback entry points; 4 KiB staging buffers.

**Still unknown:** exact string names resolved by the wrapper at runtime, library/module used for resolution, concrete socket implementation behind callbacks, game connection endpoint, packet framing and compression/encryption boundary.

No port number, frame prefix, or protocol transport has been inferred from these wrappers.
