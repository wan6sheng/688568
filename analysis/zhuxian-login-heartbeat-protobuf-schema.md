# Zhuxian 2.1198.0 login and heartbeat Protobuf field map (static recovery)

Target APK SHA-256: `4a3c83b11023d94032991f22af15d3aa84768156d221c68a82864a3a29e83a8f`.

Evidence used:
- ARM64 `libil2cpp.so` disassembly in Actions run 23 artifact `zhuxian-native-transport-analysis` (artifact ID `17897586716`).
- Matching IL2CPP metadata `dump.cs`, TypeDefIndex 15157–15161.
- The message field names/types below come from the metadata declarations; field numbers/wire types are recovered from serializer tag constants or deserializer tag comparisons.

## CG_LOGIN (message ID 1)

The serializer at RVA `0x58fbb44` emits the following tags. The values are protobuf tags, i.e. `(field_number << 3) | wire_type`.

| Field | Name | CLR type | Tag | Wire type |
|---:|---|---|---:|---|
| 1 | logintype | int | 0x08 | 0 (varint) |
| 2 | gameversion | int | 0x10 | 0 (varint) |
| 3 | programversion | int | 0x18 | 0 (varint) |
| 4 | forceenter | bool | 0x20 | 0 (varint) |
| 5 | maxpacketid | int | 0x28 | 0 (varint) |
| 6 | accountname | string | 0x32 | 2 (length-delimited) |
| 7 | token | string | 0x3A | 2 (length-delimited) |
| 8 | bios | int | 0x40 | 0 (varint) |
| 9 | bimac | string | 0x4A | 2 (length-delimited) |
| 10 | rapidvalidatecode | int | 0x50 | 0 (varint) |
| 11 | autoselectroleguid | ulong | 0x58 | 0 (varint) |
| 12 | onepushid | string | 0x62 | 2 (length-delimited) |
| 13 | accountactivation | string | 0x6A | 2 (length-delimited) |
| 14 | mediaid | int | 0x70 | 0 (varint) |
| 15 | phonemodel | string | 0x7A | 2 (length-delimited) |
| 16 | mumu | bool | 0x80 0x01 | 0 (varint) |
| 17 | devicetype | int | 0x88 0x01 | 0 (varint) |

The two-byte tags for fields 16 and 17 are normal varint-encoded protobuf tags (128 and 136).

## XX_REQUEST_HEARTBEAT (message ID 3)

Serializer RVA `0x5900548`; matching metadata TypeDefIndex 15160:

| Field | Name | CLR type | Tag | Wire type |
|---:|---|---|---:|---|
| 1 | ansi_time | int | 0x08 | 0 (varint) |
| 2 | ansi_milesec_time | long | 0x10 | 0 (varint) |

## XX_RESPONSE_HEARTBEAT (message ID 4)

Matching metadata TypeDefIndex 15161 declares:

| Field | Name | CLR type | Field number | Wire type |
|---:|---|---|---:|---|
| 1 | ansi_milesec_time | long | 1 | 0 (varint) |
| 2 | tick_milesec_time | long | 2 | 0 (varint) |

Run 24 disassembly confirms the response serializer at RVA `0x5900d5c` emits tags `0x08` and `0x10`, and the response deserializer at RVA `0x5900908` compares against the same tags. Therefore both response fields are directly confirmed: field 1 `ansi_milesec_time` and field 2 `tick_milesec_time`, wire type 0 (varint).

## GC_LOGIN_RET (message ID 2): first 15 fields

The deserializer at RVA `0x58fcd94` compares incoming tags. Matching CLR metadata TypeDefIndex 15159 supplies the field names and types.

| Field | Name | CLR type | Tag | Wire type |
|---:|---|---|---:|---|
| 1 | result | int | 0x08 | 0 (varint) |
| 2 | validateprocessfailcode | int | 0x10 | 0 (varint) |
| 3 | validatefailcode | int | 0x18 | 0 (varint) |
| 4 | validatefailmsg | string | 0x22 | 2 (length-delimited) |
| 5 | rapidvalidatecode | int | 0x28 | 0 (varint) |
| 6 | roleguidlist | List<ulong> | 0x30 | 0 (varint; repeated) |
| 7 | rolenamelist | List<string> | 0x3A | 2 (length-delimited; repeated) |
| 8 | roleprofessionlist | List<int> | 0x40 | 0 (varint; repeated) |
| 9 | rolelevellist | List<int> | 0x48 | 0 (varint; repeated) |
| 10 | rolesexlist | List<int> | 0x50 | 0 (varint; repeated) |
| 11 | rolehairvisuallist | List<int> | 0x58 | 0 (varint; repeated) |
| 12 | rolefacevisuallist | List<int> | 0x60 | 0 (varint; repeated) |
| 13 | roleweaponvisuallist | List<int> | 0x68 | 0 (varint; repeated) |
| 14 | roletalismanvisuallist | List<int> | 0x70 | 0 (varint; repeated) |
| 15 | rolebodyvisuallist | List<int> | 0x78 | 0 (varint; repeated) |

This table is deliberately limited to the first 15 fields whose tags are visible in the captured deserializer range. It is not the complete `GC_LOGIN_RET` schema; later world-state, role appearance, VIP-cost and other fields remain to be mapped.

## Status and cautions

- Message IDs 1–4 bypass the game's XOR payload transform, so these login/heartbeat payloads can be encoded/decoded without the unresolved XOR key.
- `CG_LOGIN` field numbering and wire types are directly observed in the serializer.
- The first 15 `GC_LOGIN_RET` tags are directly observed in the deserializer and correlated to the metadata field order.
- No account/token issuer, server endpoint, server-side login acceptance logic, or successful original-client login is established by this static schema recovery.
- Do not fabricate a successful login response or reuse real third-party tokens. The Kotlin implementation is a protocol codec/test scaffold only.

## GC_LOGIN_RET result enum

The matching metadata declares these response result values:

| Value | Name |
|---:|---|
| 0 | SUCCESS |
| 1 | FAIL_VALIDATEPROCESS |
| 2 | FAIL_READROLELIST |
| 3 | FAIL_ALREADYLOGIN |
| 4 | FAIL_QUEUEFULL |
| 5 | FAIL_NEEDFORCEENTER |
| 6 | FAIL_PACKETNOTMATCH |
| 7 | FAIL_VERSIONNOTMATCH |
| 8 | FAIL_ONLYALLOWGM |
| 9 | FAIL_IPWHITELISTLIMIT |
| 10 | FAIL_PLATFORMRESTRICT |
| 11 | FAIL_PCNOTALLOWLOGIN |

This is a client-side enum definition, not evidence that the private server can satisfy the corresponding authentication, version, or platform checks.
