# Run 53 — XOR metadata lookup result and correction

Date: 2026-12-26

## Execution
GitHub Actions run 51916301902 completed successfully. Artifact `zhuxian-native-transport-analysis` (artifact ID 17899856518, SHA-256 `e8349a755be772e66ef10f85cacf7340c72212f9ee54f22f028838ce13c90c6b`) contains the expected ARM64 disassembly and metadata dumps.

## Confirmed static-constructor flow
`XorCrypto..cctor` at RVA `0x552DAE8` invokes metadata-usage lookup with indices `0xB757` and `0x5297`. If the lookup reports no resolved entry, it falls back to object fields at offsets `+0x30` and `+0x38`. If resolved, the returned object is passed to the static-field assignment trampoline at `0x51C9C38`.

The helper at `0x53E9C24` performs a bounds check against a runtime metadata table and tests whether the selected entry pointer is non-null. The helper at `0x53E9CD8` returns the selected pointer. This is runtime metadata-usage resolution, not a direct lookup into the global-metadata string-literal row table.

## Important correction
The Run 53 helper script's attempt to interpret the 64-bit values read at file offsets `0x8AEA448` and `0x8AB7E48` as literal indices is not valid. It reports values `0x00120000` and `0x001E0000`, both outside the literal table, and therefore does not recover the key. The earlier candidate-token interpretation (low 28 bits as a literal row) is not established for these specific entries.

The table head at file offset `0x8A8E990` does contain tagged-looking values such as `0xA0007197`, but that observation alone does not prove that either constructor lookup index resolves to one of those values. The adjacent metadata object bytes resemble literal metadata, but their relationship to the two constructor fields still needs a verified pointer/usage-table walk.

## Status
- Packet framing and XOR branch behavior remain confirmed by the earlier transport analysis.
- The actual runtime values assigned to `XorCrypto.s_Key` and `s_KeySize` are **not yet recovered**.
- Do not hardcode a candidate key or claim original-client compatibility.
- Next analysis should trace the runtime table object loaded through the vtable/static metadata path, establish its true base and entry layout, and follow the resolved object into the two static fields. Then validate any recovered string against `_Xor` and packet encode/decode call sites.
