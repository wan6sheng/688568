# Zhuxian native socket export and stream wrapper findings

Target: ARM64 `libil2cpp.so` from APK SHA-256 `4a3c83b11023d94032991f22af15d3aa84768156d221c68a82864a3a29e83a8f`.

Workflow run: https://github.com/wan6sheng/688568/actions/runs/51907808609

## Confirmed native exports

The ELF dynamic symbol table exports these functions:

- `ReadZStream` at RVA `0x82a3f54`, size 224 bytes.
- `WriteZStream` at RVA `0x82a4034`, size 168 bytes.
- `CreateNLSocket` at RVA `0x82a4138`.
- `ReadEvents` at RVA `0x82a4150`.
- `CloseNLSocket` at RVA `0x82a4168`.

## ReadZStream / WriteZStream behavior

The disassembly confirms these functions operate on a native stream object and callback slots:

- Both reject null stream/buffer pointers and negative lengths.
- `ReadZStream` stores the supplied destination pointer and requested length in a stream state object, then calls an indirect function pointer with a 4096-byte request when the internal buffer is empty. It updates consumed/available byte counters and repeats until the request is satisfied or the callback reports a terminal/error condition.
- `WriteZStream` stores the source pointer and length, initializes a 4096-byte staging buffer when needed, and repeatedly calls an indirect callback to flush/write staged data. A helper at `0x82a40dc` finalizes/flushes the stream when the staging buffer is exhausted.

This is evidence of a buffered stream abstraction with callback-driven I/O. It is not yet proof that the callback is a direct libc `send` or `recv` call.

## Native socket exports are dynamic wrappers

`CreateNLSocket`, `ReadEvents`, and `CloseNLSocket` are very small exported wrappers. Each materializes a string pointer from a read-only segment, calls a shared resolver at `0x833cdb8`, then calls a shared invoker at `0x833bb28` with a null second argument.

The wrappers therefore dispatch through a dynamic symbol/delegate mechanism. The exact resolved function names and the ultimate implementation are not established by this short wrapper disassembly alone. The new workflow pass adds disassembly of the resolver, invoker, stream callbacks, and the referenced read-only string bytes.

## Confidence / remaining work

**Confirmed:** exported native stream/socket wrapper names; 4 KiB staging behavior; callback-driven read/write; dynamic resolver/invoker wrapper pattern.

**Not confirmed:** exact resolved symbols for the three wrappers, the callback's concrete target, game protocol frame format, or a direct call chain from `ProtoPacket.SendPacket` into libc socket APIs.

Do not infer the MMORPG server port or frame header from these wrappers. The GM bridge port 17890 remains unrelated unless independent evidence connects it.
