# Zhuxian endpoint-to-SocketAPI trace — round 63

Date: 2026-12-26  
Target: `laohu_Android_ZS_2_1198_0_202611111506_zx_4.7.37_30_signed.apk`  
Source artifact: `zhuxian-native-transport-analysis` (run `51941242197`, artifact `17909871327`, SHA256 `46044c1b6f3281deb22e6fd15e11adf5eb1e0d08c9db56f6ce2e796b86a33a34`)

## Confirmed from static disassembly

1. The endpoint string consumed by the game connection path is obtained in the function around RVA `0x4c5a930`. In its connect block:
   - `0x4c5ab3c` loads a string-like value from the network state object at `[x8 + 0x68]` and passes it to helper `0x4688ee8`.
   - `0x4688ee8` is a string normalization/conversion helper (it handles a managed string-like input and returns a string-like object); it is not itself a server-list parser.
   - `0x4c5ab74` loads a 32-bit value from `[x8 + 0x70]` into `w20`.
   - `0x4c5ab9c–0x4c5abbc` passes the socket object, converted address, port-like 32-bit value, and callback/context to `SocketAPI.Connect` at `0x552ce7c`.

2. The callsite establishes a strong internal game-network path:
   `NetworkLogic` state fields (address-like + port-like) → address conversion → `SocketAPI.Connect`.
   This is materially stronger than merely observing generic libc socket imports.

3. The server-list line parser at `0x476eeac` splits a line on TAB and reads a structured set of fields. The list records include server ID, world ID, name, IP, port, and state/display fields (as separately recovered in earlier rounds).

4. The generic field-conversion helper at `0x77a565c` has numerous callers. Its caller at `0x403a09c` writes a converted integer into a local field, but the currently captured evidence does not establish that this particular field, or any particular server-list row, is the source of the address and port fields consumed at `0x4c5ab3c/0x4c5ab74`.

## Not yet proven

- No complete def-use chain has yet connected the parsed `ServerList.txt` row `127.0.0.1:3341` to the state fields at offsets `+0x68` and `+0x70`.
- We have not established whether the runtime selects `ServerList.txt`, `ServerList_Reset.txt`, a remotely downloaded list, or a later transformed/cached list.
- The endpoint helper and `SocketAPI.Connect` callsite do not reveal the protocol handshake, framing, encryption key, or a usable server implementation.
- No live client-to-local-server connection has been demonstrated.

## Next analysis

Trace writes to the network state object fields `+0x68` and `+0x70` backwards from the `0x4c5a930` connect path, then correlate those writes with the server-list record selection and conversion path. Only after that data flow is proven should a localhost test row be treated as an actionable client endpoint. Separately, recover the actual framing and handshake from serializer/crypto callsites before implementing a compatible test listener.

## Evidence files

- `NetworkLogic.socket-connect-path.asm`
- `NetworkLogic.connect-update.asm`
- `NetworkLogic.endpoint-string-helper.asm`
- `SocketAPI.Connect.callers.txt`
- `LoginData.server-list-line-parsers.asm`
- `ServerList.field-conversion-helper.asm`
- `ServerList.field-conversion.callers.txt`
- `SocketAPI.address-conversion.asm`
- `SocketAPI.endpoint-helper.asm`
