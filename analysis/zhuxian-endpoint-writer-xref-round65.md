# Zhuxian endpoint writer full-image xref — round 65

## Result

Workflow run: [51941921591](https://github.com/wan6sheng/688568/actions/runs/51941921591)  
Commit analyzed: `e4d77aa430bb5defa7408d1fe6d924625b6f6cb21`  
Artifact: `zhuxian-native-transport-analysis` (ID `17910180769`, SHA-256 `ecb7ac993286471ac5fcd5e5898f9a351fb3c032ab8453d8782bd181fa450979`)

The full-image direct-call/tail-branch scan found one direct tail-branch to `0x4c5a744`, at `0x46fa0e4`. The branch site prepares these registers:

- `x0 = x21`
- `w1 = w19`
- `x2 = x20`
- `x3 = 0`

The target is the endpoint-state writer previously traced in round 64. That writer stores its incoming address and port arguments into the connection context, which the connect path later reads before calling `SocketAPI.Connect` at `0x552ce7c`.

This closes one missing link: there is a concrete direct tail-call site supplying the endpoint writer. It does **not** yet establish where the caller's `x21` and `w19` values originated. In particular, this result alone does not prove that the values came from `assets/ServerList.txt`, that the bundled localhost row was selected, or that a local server connection succeeds.

## Other round-65 observations

- The endpoint writer caller's full register provenance requires a wider disassembly window; round 66 captures the body around `0x46fa0e4`.
- The APK contains `assets/ServerList.txt` (10,729 bytes) and `assets/ServerList_Reset.txt` (2,740 bytes), but their runtime selection/override path remains unproven.
- The LoginData URL accessors/callers are distinct from the direct endpoint writer xref in this scan; do not treat the character-data sync URL as the game socket endpoint.
- XOR-key recovery remains unresolved. Candidate metadata usage entries `0xB757` and `0x5297` did not decode as valid string-literal indices under the tested mapping.

## Next step

Trace the caller function around `0x46fa0e4` to determine how `x21` (address), `w19` (port), and `x20` (callback/context) are populated, then connect those values to the server-list parser/selection path if the data flow supports it.
