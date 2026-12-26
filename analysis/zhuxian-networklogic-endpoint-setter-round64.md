# Zhuxian NetworkLogic endpoint setter trace — round 64

Date: 2026-12-26  
Target APK: `laohu_Android_ZS_2_1198_0_202611111506_zx_4.7.37_30_signed.apk`

## Confirmed call and state flow

Static ARM64 disassembly of `NetworkLogic` shows a concrete endpoint setter/connection sequence:

1. Function `0x4c5a744` receives three meaningful incoming values:
   - `x0` is copied to `x21`;
   - `w1` is copied to `w20`;
   - `x2` is copied to `x19`.
2. On the active branch around `0x4c5a86c–0x4c5a894`, it stores:
   - `x21` into the connection context at offset `+0x68`;
   - `x19` into a nested/context field at offset `+0x78`;
   - `w20` at the adjacent offset `+0x70` (via `stur w20, [x0, #-0x8]` after the pre-indexed `+0x78` store).
3. It then calls `0x4c5a930`.
4. The connect routine at `0x4c5a930` later reads the endpoint data from the connection context:
   - `0x4c5ab40–0x4c5ab44`: loads the address-like string field at `+0x68` and passes it through `0x4688ee8`;
   - `0x4c5ab6c–0x4c5ab74`: loads the associated endpoint object and 32-bit port-like field at `+0x70`;
   - `0x4c5ab9c–0x4c5abbc`: passes the address, port and callback to `SocketAPI.Connect` at `0x552ce7c`.

This closes the local dataflow between the arguments supplied to `0x4c5a744`, the stored connection state, and the later `SocketAPI.Connect` call. It does **not** yet identify the upstream caller's source values.

## Still unproven

- Whether the values passed to `0x4c5a744` originate from the bundled `ServerList.txt`, `ServerList_Reset.txt`, a remote list, or another configuration source.
- Whether the bundled localhost entry `127.0.0.1:3341` is selected at runtime in this client build.
- The complete socket handshake, packet framing, encryption setup, and server-side compatibility.

## Next step

Inspect all callers of `0x4c5a744` and their register setup. Trace the address and port arguments backward to the selected server-list row and runtime configuration source. Workflow run 64 adds this caller-context capture.

## Evidence

- `NetworkLogic.connect-update.asm` — function entry and endpoint argument preservation.
- `NetworkLogic.socket-connect-path.asm` — endpoint fields stored, read, and passed to `SocketAPI.Connect`.
- `Game.SocketAPI.Connect.asm` — callee consumes address and port parameters.
- Prior endpoint-path report: `analysis/zhuxian-endpoint-to-socketapi-round63.md`.

## Round 64 caller-search limitation

The generated `NetworkLogic.endpoint-setter.callers.txt` inventory is empty. The narrower app-code index therefore did not recover a direct caller for `0x4c5a744`; this is not evidence that the function is unused, because indirect dispatch or callers outside that index remain possible. Round 65 adds a full-image direct-call/tail-branch scan specifically for this function. Do not infer the selected server-list row from the setter's parameter stores alone.

The same run's XOR metadata-usage decoder did not resolve the candidate usage tokens `0xB757` and `0x5297` as string-literal indices: both candidates exceed the literal table bounds under the tested mapping. The XOR key remains unresolved; no key value is claimed.
