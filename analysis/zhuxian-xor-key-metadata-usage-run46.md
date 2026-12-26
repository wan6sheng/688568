# IL2CPP metadata-usage lookup findings — run 46

Target APK: `laohu_Android_ZS_2_1198_0_202611111506_zx_4.7.37_30_signed.apk`

Run 46 completed successfully: https://github.com/wan6sheng/688568/actions/runs/51915431583

Artifact: `zhuxian-native-transport-analysis`, ID `17898947763`, SHA-256 `cf426567284ec5734258efb90f093d4f75eb81a4adbe4af8d5b019450ab86147`.

## Corrected interpretation

The `XorCrypto` static constructor at RVA `0x552DAE8` passes immediate values `0xB757` and `0x5297` to helper RVA `0x53E9C24`, then conditionally calls helper RVA `0x53E9CD8`.

The first helper is not a direct string-literal table decoder. Its code:
- loads a runtime metadata/usage structure through a global pointer;
- reads a count at structure offset `0x18`;
- bounds-checks the supplied integer;
- indexes an 8-byte entry array beginning at offset `0x20);
- returns whether the selected entry is non-null.

The second helper returns the selected entry pointer after the same bounds check. This establishes that the constructor arguments are runtime metadata-usage lookup keys/indices, not direct row numbers in the global metadata string-literal table.

The global metadata header reports version 31, string-literal table offset `0x100`, size `0x457a0`, and string-literal data offset `0x458a0`. Interpreting `0xB757` as a literal row is out of range; this is expected under the corrected metadata-usage interpretation and must not be used to infer any string value.

## Constructor fallback behavior

At `0x552DB88`, the constructor attempts lookup for `0xB757`. If unavailable, it reads a fallback object pointer from the static storage at `[x19 + 0x30]`. If available, it resolves the pointer and branches to a runtime static-field assignment helper at `0x51C9C38).

The second lookup repeats the same pattern for `0x5297`, with fallback storage at `[x19 + 0x38]`.

The constructor later initializes the key and key-size fields from the resolved/fallback string object. The actual string content is **not yet recovered** by this analysis.

## Next step

Run 47 adds targeted disassembly for:
- `0x53E9D54–0x53E9F40`: metadata usage resolution and fallback path;
- `0x51C9C38–0x51C9D20`: static-field assignment trampoline.

Then correlate the usage entries with the IL2CPP metadata registration/usage tables and verify the final managed string object and its contents. The XOR key remains **unresolved** until that correlation succeeds.
