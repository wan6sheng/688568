# Zhuxian transport reverse engineering — third-pass instruction-level clarification

Target: ARM64 `libil2cpp.so` from APK SHA-256 `4a3c83b11023d94032991f22af15d3aa84768156d221c68a82864a3a29e83a8f`.

Evidence artifact: workflow run https://github.com/wan6sheng/688568/actions/runs/51907198496

## Exact Protobuf wire-tag path

At RVA `0x58f9d18`:

- The helper receives a 32-bit value in `w0`, keeps the low byte (`and w21, w20, #0xff`), and checks the continuation bit (bit 7).
- The non-continuation path computes `tag >> 3` at `0x58f9d74`.
- The continuation path calls the varint reader at `0x58f9704`, then computes `tag >> 3` at `0x58f9dac`.
- It computes `tag & 7` at `0x58f9dc0` and stores the parsed field-number / wire-type pair into a small runtime record.
- The paired reconstruction path at `0x58f9de0` combines the stored values using `wireType | (fieldNumber << 3)` at `0x58f9e30`.

At RVA `0x58fa670`, the varint reader:
- tests bit 7 for continuation;
- masks each byte with `0x7f`;
- shifts successive 7-bit groups by increasing multiples of seven;
- combines groups with OR;
- limits the shift/count path and enters an error path on malformed/overlong input.

At RVA `0x58fa7c4`, the paired writer:
- emits low 7-bit chunks;
- shifts the remaining value right by seven;
- sets bit 7 when more chunks remain.

These instructions strongly confirm standard Protobuf wire-tag and varint handling in this helper family. They do **not** reveal the concrete field numbers for each game message; that requires tracing each generated message's serializer/deserializer.

## What the stream/delegate helpers actually establish

At RVA `0x7359a74`, code derives an element count from two pointers, writes a pair of 32-bit values (one constant is 8) into a cursor-associated buffer, and advances a pointer by 12 bytes after recording an object reference. This is consistent with a managed buffer/cursor bookkeeping structure. It is **not** evidence of a TCP frame header.

At RVA `0x7359b5c`, the code prepares a temporary buffer, calls the preceding buffer helper, then invokes `0x734803c`.

At RVA `0x734803c`, the entry point indexes a function/delegate table and calls a target through an indirect branch. The inspected range is dominated by runtime/delegate setup and does not expose a concrete `socket`, `connect`, `send`, or `recv` call. Do not label this address as the game's socket send function.

At RVA `0x735d51c`, the code appends a 12-byte record containing a zero word and a supplied 32-bit value to a cursor-managed structure. Neighboring functions store narrowed 8-bit/16-bit variants and read indexed records. This looks like typed message/field bookkeeping, not network framing.

## Revised confidence

**Confirmed**
- The parser reads a Protobuf-style tag, handles continuation, and splits field number and wire type.
- The paired helper reconstructs the tag from field number and wire type.
- The varint reader/writer use 7-bit groups and continuation bits.
- The examined stream/delegate helpers manipulate cursor/buffer records and dispatch indirectly.

**Not confirmed**
- Outer transport frame length/header and byte order.
- Compression/encryption boundaries.
- Concrete network socket call chain or server host/port.
- Per-message field numbers and exact serialized schemas.
- Whether any specific buffer record is used as the outer network frame.

## Next step
Inspect ELF dynamic imports/relocations and then follow actual callers of the managed networking abstraction. The newly added workflow step inventories networking-related dynamic symbols and relocations. Its execution result must be checked before drawing conclusions from it.
