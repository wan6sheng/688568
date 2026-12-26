# Zhuxian 2.1198.0 role create/select protocol map

Target APK SHA-256: `4a3c83b11023d94032991f22af15d3aa84768156d221c68a82864a3a29e83a8f`.

This report combines the target `dump.cs` field declarations with the matching ARM64 IL2CPP serializer/deserializer bodies from native analysis run 38. Message IDs are from the client's ProtoPacket wrappers.

## Client requests

### CG_CREATE_ROLE — message ID 23

Serializer RVA `0x590b0c4`. The emitted protobuf tags and backing field offsets establish:

| Field | Tag | Wire | Name | Type |
|---:|---:|---:|---|---|
| 1 | 0x0a | 2 | name | string |
| 2 | 0x10 | 0 | sex | int32 |
| 3 | 0x18 | 0 | profession | int32 |
| 4 | 0x20 | 0 | defaulthairvisual | int32 |
| 5 | 0x28 | 0 | defaultfacevisual | int32 |
| 6 | 0x30 | 0 | defaultbodyvisual | int32 |
| 7 | 0x3a | 2 | activationcode | string |
| 8 | 0x40 | 0 | storymode | int32 |
| 9 | 0x4a | 2 | agentAdParamId | string |
| 10 | 0x52 | 2 | agentAdParamChannel | string |
| 11 | 0x5a | 2 | packagename | string |
| 12 | 0x60 | 0 | ornamentVisible | bool |

### CG_SELECT_ROLE — message ID 24

Serializer RVA `0x590b85c`; generated class `CG_SELECT_ROLE` declares the same fields.

| Field | Tag | Wire | Name | Type |
|---:|---:|---:|---|---|
| 1 | 0x08 | 0 | roleguid | uint64 |
| 2 | 0x12 | 2 | agentAdParamId | string |
| 3 | 0x1a | 2 | agentAdParamChannel | string |
| 4 | 0x22 | 2 | packagename | string |

## Server responses

### GC_SELECT_ROLE_RET — message ID 25

Deserializer RVA `0x590bdec`; generated class fields and tag dispatch establish:

| Field | Tag | Wire | Name | Type |
|---:|---:|---:|---|---|
| 1 | 0x08 | 0 | result | int32 / RESULT |
| 2 | 0x10 | 0 | playerGuid | uint64 |
| 3 | 0x18 | 0 | freezeminute | int32 |
| 4 | 0x20 | 0 | freezereason | int32 |
| 5 | 0x28 | 0 | startfreeze | int64 |

Results: SUCCESS=0, FAIL=1, FAIL_FREEZE=2.

### GC_CREATE_ROLE_RET — message ID 26

Deserializer RVA `0x590c504`; generated class fields establish:

| Field | Tag | Wire | Name | Type |
|---:|---:|---:|---|---|
| 1 | 0x08 | 0 | createresult | int32 / CREATE_ROLE_RESULT |
| 2 | 0x12 | 2 | name | string |
| 3 | 0x18 | 0 | sex | int32 |
| 4 | 0x20 | 0 | profession | int32 |
| 5 | 0x28 | 0 | guid | uint64 |
| 6 | 0x30 | 0 | hairvisual | int32 |
| 7 | 0x38 | 0 | facevisual | int32 |
| 8 | 0x40 | 0 | bodyvisual | int32 |
| 9 | 0x48 | 0 | createroletime | int64 |

Create results: SUCCESS=0; FAIL=1; NAMEEXIST=2; NAMESCREENING=3; LONGNAME=4; GUIDEXIST=5; OVERNUM=6; ACTIVATION=7; ACCOUNTFREEZE=8.

## Kotlin implementation

- `GameRoleMessages.kt`: request models, decoders, and response payload builders.
- `GameRoleMessagesTest.kt`: round-trip request checks and response tag checks.

This is message-schema support only. It does not yet prove the client will accept a locally generated role list or transition into a world. Character persistence, name validation, account-to-role ownership, the full login response, world bootstrap, and encrypted packet IDs remain separate tasks.
