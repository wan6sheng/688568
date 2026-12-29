# Scene bootstrap implementation status

Target APK: `laohu_Android_ZS_2_1198_0_202611111506_zx_4.7.37_30_signed.apk`
SHA-256: `4a3c83b11023d94032991f22af15d3aa84768156d221c68a82864a3a29e83a8f`

## Confirmed from IL2CPP metadata

- Message ID 32 is `GC_ENTER_SCENE`.
- Its 13 declared CLR fields and types are listed in `zhuxian-scene-bootstrap-schema.md`.
- Message ID 33 is `CG_ENTER_SCENE_OK`.
- Message IDs 34 and 35 are `GC_CREATE_NPC` and `GC_CREATE_PLAYER`.

## Implemented and native-confirmed

- `GcEnterScenePayload.kt` encodes all 13 fields using field numbers and wire types recovered from the native `GC_ENTER_SCENE` deserializer at RVA `0x590f0dc`.
- `GC_ENTER_SCENE` mapping: fields 1–5, 9–10 and 13 are varints; fields 6–8 are fixed32 floats; fields 11–12 are length-delimited strings; field 4 is repeated int32.
- `CG_ENTER_SCENE_OK` serializer constants confirm tags `0x08`, `0x10`, `0x1a`, `0x22`, `0x2a`, `0x32`, `0x38`, and `0x40` for its eight declared fields.
- `GcEnterScenePayloadTest.kt` now includes golden-byte assertions for every scene field/tag, repeated values, float wire bytes, and the outer frame round-trip.

## Remaining limitations

- Native tag recovery confirms the wire schema, not the correct runtime values or required-field combination for a valid scene entry.
- The current self-test and golden bytes do not establish original-client scene compatibility.
- `GC_CREATE_PLAYER` and `GC_CREATE_NPC` still need complete field mapping and server-side payload implementations before faithful scene entity replication.
- Scene resource readiness/order and the original client's actual `CG_ENTER_SCENE_OK` response still need integration validation.

## Transport facts remain separately confirmed

The outer frame uses a 4-byte big-endian total length (including the 6-byte header), a 2-byte big-endian message ID, and payload bytes. Message IDs 1..4 bypass repeating XOR; other IDs use the confirmed 8-byte ASCII key `#{37348}`. See `zhuxian-networklogic-frame-xor-confirmed.md` and `zhuxian-xor-key-confirmed.md`.
