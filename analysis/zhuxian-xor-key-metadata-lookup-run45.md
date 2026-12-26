# XOR key metadata lookup: run 45 correction

Target: `laohu_Android_ZS_2_1198_0_202611111506_zx_4.7.37_30_signed.apk`

Run 45: https://github.com/wan6sheng/688568/actions/runs/51915334459

## Evidence

The `XorCrypto` static constructor passes the immediate value `0xB757` to the runtime lookup helper at RVA `0x53E9C24`, and then calls the related helper at `0x53E9CD8`. This value must not be assumed to be a direct row index in the metadata string-literal table.

The run-45 extraction reads the global metadata header as version 31:
- stringLiteralOffset = `0x100`
- stringLiteralSize = `0x457a0`
- stringLiteralDataOffset = `0x458a0`
- stringLiteralDataSize = `0xc520c`

The table has `0x457a0 / 8 = 35,792` rows. Direct indices `0xB756` and `0xB757` are outside that table. The corrected extraction therefore reports `OUT_OF_RANGE` instead of fabricating a string.

## Next analysis

Run 46 adds ARM64 disassembly for the lookup helpers:
- `0x53E9B80–0x53E9E80`
- `0x53E9C24–0x53E9CD8`
- `0x53E9CD8–0x53E9E00`

The next step is to determine whether the immediate is a metadata-usage token, a generated literal ID, or another runtime key, and follow the helper's actual table lookup. The XOR key remains **unresolved** until the resulting string object is recovered and cross-checked against `XorCrypto.s_Key` initialization.
