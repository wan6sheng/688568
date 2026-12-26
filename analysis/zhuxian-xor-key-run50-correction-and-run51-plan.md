# Run 50 correction: ELF relocation slot mapping and metadata-usage tokens

Run 50: https://github.com/wan6sheng/688568/actions/runs/51915994826

Artifact ID: `17898963231`; SHA-256 `8eacd5cb9ec944ffceade695bc8169b9a5c4a3e484f7413048e4dff82af10316`.

## Correction to the previous run-48 interpretation

The run-50 ELF program headers show that virtual address `0x8711A50` belongs to the PT_LOAD segment beginning at VA `0x83C3BB0`, file offset `0x83BBBB0`. The VA-to-file mapping is therefore:

`file_offset = VA - 0x8000`

Thus VA `0x8711A50` maps to file offset `0x8709A50`. The earlier `XorCrypto.key-source-pointer.hex` dump at `0x8709A50` was correctly mapped; its all-zero contents are expected for a RELATIVE relocation slot before the dynamic loader applies the relocation. The relocation record is authoritative for the runtime value.

The run-50 added dump at `0x8710A50` was at the wrong file offset and must not be used. The earlier report statement claiming the `0x8709A50` mapping was incorrect is withdrawn.

## What the metadata table bytes suggest (not yet a recovered key)

The runtime metadata-usage table at VA `0x8A9A990` maps to file offset `0x8A8E990`. Its initial entries contain little-endian 64-bit values such as `0x00000000A0007197`, `0x00000000A0007199`, and so on.

These values resemble tagged IL2CPP metadata-usage tokens. The low 28 bits of the first value are `0x7197`, a valid index in this APK's string-literal table. This is a promising lead, but the table entry at the exact usage indices `0xB757` and `0x5297` must be read and checked before interpreting either low bits as a string-literal index.

## Run 51

Run 51 adds a parser that:
- reads the exact usage-table entries at indices `0xB757` and `0x5297`;
- separates token kind and candidate metadata index;
- resolves candidate string-literal rows using the APK's own global-metadata header and bounds;
- records the raw table bytes so the interpretation can be independently checked.

The XOR key remains **unconfirmed** until the exact usage entries resolve to the string consumed by `XorCrypto` and its expected length/encoding is verified.
