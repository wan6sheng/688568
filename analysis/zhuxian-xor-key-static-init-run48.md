# XorCrypto static initialization — run 48 findings and offset correction

Target APK: `laohu_Android_ZS_2_1198_0_202611111506_zx_4.7.37_30_signed.apk`.

Run 48 completed successfully: https://github.com/wan6sheng/688568/actions/runs/51915823364

Artifact ID: `17899113718`; SHA-256 `206286a67281b2d19631eef4bfe1032cbdaa386814e261211b47fd1355cb94e9`.

## Confirmed from the disassembly

- The code at `0x552DB88` performs a metadata-usage lookup using key `0xB757`; if the lookup fails, it loads the fallback pointer from the object at `[x19 + 0x30]`.
- The following block repeats the operation for `0x5297`, with fallback at `[x19 + 0x38]`.
- On successful lookup, the resolved object is passed through the runtime static-field assignment trampoline at `0x51C9C38`.
- The trampoline constructs/updates a runtime metadata container and routes through helper routines; it is not a simple string copy.
- The runtime class initialization helper at `0x763C5E0` obtains a class static-data block through the vtable/static-fields pointer at offset `0xB8`; the two fallback slots are at offsets `0x30` and `0x38`.

## Important correction

The prior run 48 workflow dump named `XorCrypto.key-source-pointer.hex` used file offset `0x8709A50`, which is not the file-backed slot corresponding to virtual address `0x8711A50`. That dump is all zeroes and is not evidence about the pointer.

The dynamic relocation listing does show:
- VA `0x8711A50` → VA `0x8A9A990`
- VA `0x8711A58` → VA `0x8A7F500`
- VA `0x8711A60` → VA `0x8A05278`

The data at VA `0x8A9A990` appears to be a table of pointers into the global metadata blob, not the ASCII key itself. The string content is therefore still not recovered.

## Next action

Run 49 corrects the VA-to-file-offset mapping (PT_LOAD delta 0x1000), dumps the exact global pointer slot and metadata table, and disassembles the runtime class initialization and metadata-entry comparison helpers. The XOR key remains **unresolved** pending correlation to the actual managed string object.
