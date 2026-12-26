# Native transport run 16 — callback-dispatch correction

APK target: SHA-256 `4a3c83b11023d94032991f22af15d3aa84768156d221c68a82864a3a29e83a8f`.

## Confirmed observations

### 1. The call from ProtoPacket.SendPacket reaches a generic dispatcher, not a proven socket writer

The send helper at RVA `0x51b8cfc` calls `0x734803c`. In the run-16 disassembly:

- `0x734803c` loads an entry from an object-associated function table using an index (`ldr x1, [x8, w1, sxtw #3]`).
- It computes an argument-record address using a 12-byte stride (`smaddl x2, w7, #12, x9`).
- It then calls the large shared routine at `0x7348080`.
- The routine at `0x7348080` performs one-time initialization and then dispatches on runtime type tags, including a switch over values up to `0xb4`, and branches into generic value-handling paths.

The six indirect-call sites in the expanded range are at `0x7349ac8`, `0x7349adc`, `0x7349ee0`, `0x734a2d0`, `0x734a840`, and `0x734baf8`. Their instructions load method pointers from object vtables and invoke them with `blr`. These are generic virtual/interface calls; the static evidence does not identify them as OS socket writes.

**Correction:** the earlier shorthand calling `0x734803c` a transport callback/delegate target was too strong. It is a generic dispatch path reached from the send helper, not a proven socket send implementation. Do not implement protocol framing or a Kotlin socket adapter based on this address.

### 2. The stream/receive range contains many virtual method calls

The expanded `0x7359000–0x735e000` range has 40 indirect branch-and-link sites. Examples:

- `0x73593f8`, `0x7359530`, `0x73596f8`: load method pointers at vtable offsets `0x658/0x660`.
- `0x735a870`: loads an indirect target from an object field at `+0x18` and invokes it with three arguments.
- `0x735a8a4`, `0x735a9e0`, `0x735de94`: load method pointers at vtable offsets `0x498/0x4a0`.
- `0x735b10c`: loads a method pointer at vtable offsets `0x2c8/0x2d0`.

These establish dynamic dispatch in the stream/receive helper region. They do not yet identify the concrete runtime object type or prove which virtual call reaches libc `send/recv`.

### 3. The native socket implementation remains a separate layer

The focused socket implementation range still contains direct calls to `getaddrinfo`, `socket`, `connect`, `poll`, `recvfrom`, `send`, `sendmsg`, and `recvmsg`. The missing link is the runtime object/callback registration that connects the managed packet/stream path to those concrete socket calls.

## Next required analysis

1. Identify the concrete object type and vtable behind the stream calls at `0x735a870`, `0x735a8a4`, and `0x735b10c`.
2. Trace those vtable slots to their implementations, then test whether they eventually reach the socket callsites in `0x82ec200–0x82ee700`.
3. Determine the actual framing and transform order only after the call chain is joined.
4. Recover protobuf field numbers independently from each message serializer/deserializer; CLR field names alone are insufficient.

## Compatibility status

No game host/port, packet outer framing, encryption configuration, or complete login handshake is confirmed. Original-client login/scene entry remains untested. The current Ktor multiplayer prototype is not an original-client-compatible private server.
