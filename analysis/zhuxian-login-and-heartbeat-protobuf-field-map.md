# Zhuxian 2.1198.0 login and heartbeat protobuf field map

Target APK SHA-256: `4a3c83b11023d94032991f22af15d3aa84768156d221c68a82864a3a29e83a8f`.

This map is recovered from the matching ARM64 IL2CPP binary's serializer/deserializer bodies and cross-checked against the generated IL2CPP field declarations in `dump.cs`.

## CG_LOGIN (message ID 1)

The serializer writes protobuf tags directly. All listed tags and wire types are confirmed by the `CG_LOGIN.Serialize` disassembly at RVA `0x58fbb44`.

| Field number | Tag | Wire type | Field | IL2CPP type |
|---:|---:|---:|---|---|
| 1 | 0x08 | 0 | logintype | int32 |
| 2 | 0x10 | 0 | gameversion | int32 |
| 3 | 0x18 | 0 | programversion | int32 |
| 4 | 0x20 | 0 | forceenter | bool |
| 5 | 0x28 | 0 | maxpacketid | int32 |
| 6 | 0x32 | 2 | accountname | string |
| 7 | 0x3a | 2 | token | string |
| 8 | 0x40 | 0 | bios | int32 |
| 9 | 0x4a | 2 | bimac | string |
| 10 | 0x50 | 0 | rapidvalidatecode | int32 |
| 11 | 0x58 | 0 | autoselectroleguid | uint64 |
| 12 | 0x62 | 2 | onepushid | string |
| 13 | 0x6a | 2 | accountactivation | string |
| 14 | 0x70 | 0 | mediaid | int32 |
| 15 | 0x7a | 2 | phonemodel | string |
| 16 | 0x80 | 0 | mumu | bool |
| 17 | 0x88 | 0 | devicetype | int32 |

## GC_LOGIN_RET (message ID 2)

The generated class declares the following early fields. Deserializer switch tags in RVA range `0x58fcd94–0x58fea4c` confirm the first 15 fields; repeated lists accept the wire forms handled by the generated parser.

| Field number | Tag | Wire type | Field | IL2CPP type |
|---:|---:|---:|---|---|
| 1 | 0x08 | 0 | result | int32 / RESULT enum |
| 2 | 0x10 | 0 | validateprocessfailcode | int32 |
| 3 | 0x18 | 0 | validatefailcode | int32 |
| 4 | 0x22 | 2 | validatefailmsg | string |
| 5 | 0x28 | 0 | rapidvalidatecode | int32 |
| 6 | 0x30 | 0 | roleguidlist | repeated uint64 |
| 7 | 0x3a | 2 | rolenamelist | repeated string |
| 8 | 0x40 | 0 | roleprofessionlist | repeated int32 |
| 9 | 0x48 | 0 | rolelevellist | repeated int32 |
| 10 | 0x50 | 0 | rolesexlist | repeated int32 |
| 11 | 0x58 | 0 | rolehairvisuallist | repeated int32 |
| 12 | 0x60 | 0 | rolefacevisuallist | repeated int32 |
| 13 | 0x68 | 0 | roleweaponvisuallist | repeated int32 |
| 14 | 0x70 | 0 | roletalismanvisuallist | repeated int32 |
| 15 | 0x78 | 0 | rolebodyvisuallist | repeated int32 |

The class contains many later role appearance, world-routing, VIP-cost and deletion-time fields. This report intentionally does not claim the entire response schema is mapped.

## Heartbeat

- `XX_REQUEST_HEARTBEAT` (ID 3): field 1 `ansi_time` is int32, tag `0x08`; field 2 `ansi_milesec_time` is int64, tag `0x10`.
- `XX_RESPONSE_HEARTBEAT` (ID 4): field 1 `ansi_milesec_time` is int64, tag `0x08`; field 2 `tick_milesec_time` is int64, tag `0x10`.
- Both message IDs bypass the repeating XOR transform in the recovered NetworkLogic.

## Authentication boundary

`GC_LOGIN_RET.RESULT.SUCCESS=0`; failures 1–11 are named in the target metadata. A successful packet alone does not establish valid account state or role semantics. Do not fabricate official tokens or claim official-account authentication. A private test server should use its own explicitly configured test accounts and persistent role data.
