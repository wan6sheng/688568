# Scene bootstrap implementation status

Target APK: `laohu_Android_ZS_2_1198_0_202611111506_zx_4.7.37_30_signed.apk`
SHA-256: `4a3c83b11023d94032991f22af15d3aa84768156d221c68a82864a3a29e83a8f`

## Confirmed from IL2CPP metadata

- Message ID 32 is `GC_ENTER_SCENE`.
- Its 13 declared CLR fields and types are listed in `zhuxian-scene-bootstrap-schema.md`.
- Message ID 33 is `CG_ENTER_SCENE_OK`.
- Message IDs 34 and 35 are `GC_CREATE_NPC` and `GC_CREATE_PLAYER`.

## Implemented experimentally

- `GcEnterScenePayload.kt` encodes a provisional mapping of fields 1..13.
- `GcEnterSceneDecoder.kt` decodes the same provisional mapping.
- `GcEnterScenePayloadTest.kt` checks that this encoder and decoder agree and that the payload survives outer frame encode/decode.

## Critical limitation

The CLR declarations do **not** contain protobuf field numbers. The 1..13 tags in the Kotlin encoder/decoder are a hypothesis, not a recovered schema. The unit test is a self-consistency test only; it cannot establish that the original client will accept the payload.

Therefore:
- Do not send this provisional scene payload to an original client as if it were confirmed.
- Do not treat successful test execution as scene-entry compatibility.
- Keep the encoder isolated until native serializer bodies at the recovered GC_ENTER_SCENE serializer RVAs are analyzed.
- Next recover protobuf tags/wire types for GC_ENTER_SCENE and CG_ENTER_SCENE_OK, then GC_CREATE_PLAYER/GC_CREATE_NPC before wiring scene spawn into the TCP server.

## Transport facts remain separately confirmed

The outer frame uses a 4-byte big-endian total length (including the 6-byte header), a 2-byte big-endian message ID, and payload bytes. Message IDs 1..4 bypass repeating XOR; other IDs use the confirmed 8-byte ASCII key `#{37348}`. See `zhuxian-networklogic-frame-xor-confirmed.md` and `zhuxian-xor-key-confirmed.md`.
