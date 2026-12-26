# XOR key initialization follow-up — run 47

Target: exact Android APK `laohu_Android_ZS_2_1198_0_202611111506_zx_4.7.37_30_signed.apk`.

Run 47 completed successfully: https://github.com/wan6sheng/688568/actions/runs/51915598526

Artifact ID: `17899019807`; SHA-256 `ba4d060b6c3714d2d3bdc6648bf6f5a4cf1144a38064d66bf6d4b5070c233906`.

## Confirmed findings

1. The metadata usage resolver at `0x53E9C24` is more complex than a direct literal-table lookup. The additional resolver at `0x53E9D54` compares runtime metadata structures and their usage entries before returning a resolved object.
2. The `XorCrypto` static constructor at `0x552DAE8` obtains the class/type object through a runtime initialization call at `0x763C5E0`. It then accesses the class static-data area through the runtime class structure (vtable/static-fields pointer at offset `0xB8`) and reads the initialized key-related field.
3. The relocation at virtual address `0x8711A50` points to `0x8A9A990`, which is a type/metadata object region, not the key string contents themselves. The previous dump at file offset `0x8A8E990` therefore shows metadata pointer data, not a verified key string.
4. If metadata usage lookup for `0xB757` or `0x5297` fails, the constructor returns the corresponding fallback field from the static data object at offsets `0x30` and `0x38`. If lookup succeeds, it routes the result through the runtime static-field assignment helper at `0x51C9C38`.

## Status

The XOR key itself is still **not recovered**. Do not copy the metadata pointer bytes or the unrelated `MocapGlobalDefine` value into the server as a guessed key.

## Next

Run 48 adds disassembly of the runtime class initializer and static-data initialization helpers, plus dumps of the related metadata/relocation targets. This should help correlate the actual managed static string field and its backing object.
