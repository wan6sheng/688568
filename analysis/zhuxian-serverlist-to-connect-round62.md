# Zhuxian round 62 — server-list parsing to game connect path

This report narrows the next step from general networking to the client-owned server-list parser and the game-owned connect method. It is based on the exact APK's ARM64 IL2CPP disassembly and bundled assets.

## Confirmed from the extracted assets

- `assets/ServerList.txt` contains a local row: `0<TAB>9999<TAB>本机<TAB>127.0.0.1<TAB>3341<TAB>0<TAB>0`.
- `assets/ServerList_Reset.txt` is a distinct, reset-oriented list and does **not** contain that local row. Its visible normal-server entries point to separate remote endpoints.
- Therefore, the local row is present in the APK but its availability depends on which asset is selected/loaded at runtime. Presence in the package alone does not establish that the current client will show it.

## Confirmed parser behavior

- The parser body at RVA `0x476eeac` takes a tab-separated record (the code passes delimiter value 9 to its split helper).
- It validates the split result length before accessing successive entries.
- It extracts multiple columns into a server-record object, including early scalar/string columns and later optional values. The checks around the 7th, 8th and 9th fields are consistent with the documented server-list schema and optional display/open-time columns.
- This confirms that the packaged file is not merely an unused text blob: there is matching IL2CPP parsing logic for the tab-delimited records. It does not by itself prove which candidate file is chosen.

## Confirmed game-owned connect call path

- In the `NetworkLogic` connect/update region, the path at approximately `0x4c5ab9c–0x4c5abbc` obtains a connection object, a string-like value, and a 32-bit value from the connection state, then branches to `0x552ce7c`.
- `0x552ce7c` is the recovered `SocketAPI.Connect` method. Its AArch64 argument setup preserves:
  - x0: connection/socket wrapper object
  - x1: address-like argument
  - w2: 32-bit port-like argument
  - x3: callback/context argument
- This is a much stronger link between the game-owned NetworkLogic and SocketAPI than the earlier generic libc call-site inventory.
- The exact source object/field provenance of the address and port still needs a complete data-flow trace. Do not yet claim the embedded `127.0.0.1:3341` row has been proven to reach this call.

## Byte-array integer reader observations

- The helper at `0x77169f0` loads a 16-bit value from the byte-array backing store using `ldrh`.
- The helper at `0x7716a74` loads a 32-bit value using `ldr w`.
- These are native little-endian ARM loads on the current ARM64 target, but this alone is insufficient to identify which frame fields call these helpers or establish the complete wire-format byte order. The caller mapping is still required.

## Next exact targets

1. Trace the address/port fields backward from `SocketAPI.Connect` to the server-record selection and active connection state.
2. Resolve `SocketAPI.Connect`'s downstream address conversion and OS connect helper.
3. Map the 16-bit and 32-bit byte-array readers to their callsites in `NetworkLogic.ProcessInput`, then document length and message-ID byte order only when the caller data flow confirms it.
4. Determine whether runtime selection uses `ServerList.txt`, `ServerList_Reset.txt`, a downloaded replacement, or a channel-specific override.

## Evidence references

- APK SHA-256: `4a3c83b11023d94032991f22af15d3aa84768156d221c68a82864a3a29e83a8f`
- Round-61 workflow: https://github.com/wan6sheng/688568/actions/runs/51940236619
- Round-61 artifact SHA-256: `3c1fbd4153c173ca12248e29d9ac4b01c4e78346a9126d6df4a18199c36af465`
- Relevant RVAs: parser `0x476eeac`; NetworkLogic connect path `0x4c5ab9c`; SocketAPI.Connect `0x552ce7c`; 16-bit reader `0x77169f0`; 32-bit reader `0x7716a74`.

## Status

This is static analysis only. The official authentication flow, live server availability, encryption key, complete packet framing, and compatibility of a private server remain unverified. Any eventual test server should use isolated test identities and must not impersonate official authentication or payment success.
