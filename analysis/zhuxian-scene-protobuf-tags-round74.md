# Zhuxian scene protobuf tags recovered from native methods — round 74

Target APK: `laohu_Android_ZS_2_1198_0_202611111506_zx_4.7.37_30_signed.apk`
SHA-256: `4a3c83b11023d94032991f22af15d3aa84768156d221c68a82864a3a29e83a8f`

## Confirmed: GC_ENTER_SCENE (message ID 32)

The native deserializer at RVA `0x590f0dc` reads a protobuf tag into `w25`, then dispatches on the literal encoded tag values. The stores into the generated message object's data/presence fields identify the field number and wire type. This is stronger evidence than the CLR declarations alone.

| Field | Name | Wire type | Encoded tag | Native evidence |
|---:|---|---|---:|---|
| 1 | sceneclass (int32) | 0 varint | 0x08 | compares 0x08; stores value at object +0x14, presence +0x10 |
| 2 | sceneinst (int32) | 0 varint | 0x10 | compares 0x10; stores +0x1c, presence +0x18 |
| 3 | sceneinstcount (int32) | 0 varint | 0x18 | compares 0x18; stores +0x24, presence +0x20 |
| 4 | sceneactivation (repeated int32) | 0 varint | 0x20 | repeated-field append path at 0x590f3c4 |
| 5 | mainplayerserverid (int32) | 0 varint | 0x28 | compares 0x28; stores +0x3c, presence +0x38 |
| 6 | posX (float) | 5 fixed32 | 0x35 | compares 0x35; stores s0 at +0x44, presence +0x40 |
| 7 | posZ (float) | 5 fixed32 | 0x3d | compares 0x3d; stores s0 at +0x4c, presence +0x48 |
| 8 | posY (float) | 5 fixed32 | 0x45 | compares 0x45; stores s0 at +0x54, presence +0x50 |
| 9 | creat eroletime (int64) | 0 varint | 0x48 | compares 0x48; stores x0 at +0x60, presence +0x58 |
| 10 | shenwutier (int32) | 0 varint | 0x50 | compares 0x50; stores w0 at +0x6c, presence +0x68 |
| 11 | serverversion (string) | 2 length-delimited | 0x5a | string reader at 0x590f334; stores +0x78, presence +0x70 |
| 12 | servercompilerdatetime (string) | 2 length-delimited | 0x62 | string/length-delimited dispatch at 0x590f4e8; stores +0x88, presence +0x80 |
| 13 | worldbossLevel (int32) | 0 varint | 0x68 | compares 0x68; stores w0 at +0x94, presence +0x90 |

Correction: field 9 is named `createroletime` (not “creat eroletime”); the space above is typographical only.

### Native method details

- `0x590f0dc` is the primary parser loop; it reads a tag and dispatches based on exact encoded tag values.
- Varint fields route through `0x58fa670`.
- Float fields route through the reader delegate and are stored as 32-bit float values.
- String fields route through `0x58f9508`.
- Field 4 uses a repeated-value append path, not a singular int field.
- Unknown fields use the generic skip/parse helpers at `0x58f9d18` and `0x58f9e48`.

## Confirmed: CG_ENTER_SCENE_OK (message ID 33)

The serializer body beginning around `0x590fdd0` writes these encoded tag constants:

| Field number | Encoded tag | Wire type |
|---:|---:|---|
| 1 | 0x08 | 0 varint |
| 2 | 0x10 | 0 varint |
| 3 | 0x1a | 2 length-delimited |
| 4 | 0x22 | 2 length-delimited |
| 5 | 0x2a | 2 length-delimited |
| 6 | 0x32 | 2 length-delimited |
| 7 | 0x38 | 0 varint |
| 8 | 0x40 | 0 varint |

These align in declaration order with `isOK:int`, `OKCount:int`, `noticetip:string`, `noticecon:string`, `restype:string`, `ressubtype:string`, `resData:int`, and `resVersion:int`. The string values are passed through length-delimited writer helpers; integer values through varint writer helpers.

## Implementation consequence

- The Kotlin `GcEnterScenePayload.kt` field numbers/wire types are now grounded in the native deserializer and are no longer provisional.
- Add a golden-byte test for each field/tag and test the repeated `sceneactivation` encoding independently; a self-roundtrip test alone is not sufficient.
- This does not yet prove that the scene payload values, required field set, scene resource sequence, or original-client scene entry are correct.
- `GC_CREATE_NPC` and `GC_CREATE_PLAYER` deserializers were collected in this round, but their full field maps still need separate extraction and mapping. Do not treat them as complete.

## Evidence files

- `GC_ENTER_SCENE.deserialize.asm`
- `CG_ENTER_SCENE_OK.wide-context.asm`
- `GC_CREATE_NPC.deserialize.asm`
- `GC_CREATE_PLAYER.deserialize.asm`

All are from the round 73 native-analysis artifact for the exact APK SHA-256 above.
