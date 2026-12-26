# Zhuxian native transport / Protobuf helper findings — third pass

Target binary: `lib/arm64-v8a/libil2cpp.so` extracted from the APK whose SHA-256 is `4a3c83b11023d94032991f22af15d3aa84768156d221c68a82864a3a29e83a8f`.

Workflow run: https://github.com/wan6sheng/688568/actions/runs/51907198496

Artifact: `zhuxian-native-transport-analysis` (third pass).

## Confirmed from ARM64 disassembly

### 1. Protobuf field-tag decomposition

At RVA `0x58f9d18` (helper A/B/C group; see `protobuf-read-helper-c.asm`), the code masks the low three bits of a tag and shifts the tag right by three:

- `tag & 0x7` is retained as a wire-type value.
- `tag >> 3` is retained as a field-number value.

The same helper includes a path that reads a continuation-bit encoded integer and reconstructs the tag before splitting it. At RVA `0x58fa7c4` (helper B; see `protobuf-read-helper-b.asm`), the code emits 7-bit chunks and sets the high continuation bit while shifting the remaining value, consistent with varint writing.

This is strong binary-level evidence that the relevant message serialization path uses the standard Protobuf wire-tag / varint conventions. It does **not** recover the field numbers for each game message by itself.

### 2. Message field-type dispatch

At RVA `0x58f9e48` (helper D), the parser reads a type discriminator, bounds-checks it against 5, then uses a jump table to select a parsing path. Several branches dispatch into common runtime parsing helpers. This is consistent with generated typed-field parsing, but this snippet alone does not map every branch to a specific CLR field type.

### 3. Receive-side message bookkeeping

At RVA `0x735d51c` and nearby helpers, the code stores the supplied 32-bit message ID into a 12-byte-stride record structure and updates cursor pointers. Additional helpers read per-message values from indexed arrays. This is consistent with message-ID-indexed receive bookkeeping; it does not reveal the socket framing.

### 4. Stream copy / callback path

At RVA `0x7359a74`, the code calculates a count from buffer/cursor pointers, writes a small record containing a constant value `8` and the calculated count, then passes data through a callback/object method. A nearby path at `0x7359b5c` prepares a temporary buffer and invokes the previously examined helper at `0x734803c`.

The helper at `0x734803c` enters a large delegate/runtime setup path. The available range does not identify a concrete OS socket API call. It must not be labelled as the game's TCP send function.

## Confirmed versus unresolved

**Confirmed**
- The inspected serialization helper uses the standard Protobuf tag split (`field number = tag >> 3`, `wire type = tag & 7`).
- A varint write path is present.
- Receive-side code maintains records indexed by message ID.
- The stream-copy path hands data into a callback/delegate-oriented layer.

**Not yet confirmed**
- The field numbers and exact wire types for each individual message such as `CG_LOGIN`, `GC_LOGIN_RET`, `GC_ENTER_SCENE`, or `GC_CREATE_PLAYER`.
- The outer TCP packet frame/header, byte order, length semantics, compression/encryption placement, or socket endpoint.
- Whether the callback path shown here is the actual game network transport or an intermediate abstraction.
- Login token validation, server-list source, and the complete scene bootstrap sequence.

## Next reverse-engineering step

Trace callers and callees around the stream-copy callback and identify the concrete native networking implementation (connect/read/write), while independently mapping the generated Protobuf parser branches to CLR field types. Do not reuse the unrelated GM bridge's four-byte frame prefix or port 17890 as the game protocol.
