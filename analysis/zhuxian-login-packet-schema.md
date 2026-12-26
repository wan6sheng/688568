# Zhuxian 2.1198.0 login packet schema and local test-login stage

Target APK SHA-256: `4a3c83b11023d94032991f22af15d3aa84768156d221c68a82864a3a29e83a8f`.

## CG_LOGIN — message ID 1

The serializer at RVA `0x58fbb44` confirms these fields:

| Field | Name | Type | Tag | Wire |
|---:|---|---|---:|---|
| 1 | logintype | int | 0x08 | 0 |
| 2 | gameversion | int | 0x10 | 0 |
| 3 | programversion | int | 0x18 | 0 |
| 4 | forceenter | bool | 0x20 | 0 |
| 5 | maxpacketid | int | 0x28 | 0 |
| 6 | accountname | string | 0x32 | 2 |
| 7 | token | string | 0x3A | 2 |
| 8 | bios | int | 0x40 | 0 |
| 9 | bimac | string | 0x4A | 2 |
| 10 | rapidvalidatecode | int | 0x50 | 0 |
| 11 | autoselectroleguid | ulong | 0x58 | 0 |
| 12 | onepushid | string | 0x62 | 2 |
| 13 | accountactivation | string | 0x6A | 2 |
| 14 | mediaid | int | 0x70 | 0 |
| 15 | phonemodel | string | 0x7A | 2 |
| 16 | mumu | bool | 0x80 | 0 |
| 17 | devicetype | int | 0x88 | 0 |

## GC_LOGIN_RET — message ID 2

The deserializer confirms the first 15 response fields:

| Field | Name | Type | Tag | Wire |
|---:|---|---|---:|---|
| 1 | result | int | 0x08 | 0 |
| 2 | validateprocessfailcode | int | 0x10 | 0 |
| 3 | validatefailcode | int | 0x18 | 0 |
| 4 | validatefailmsg | string | 0x22 | 2 |
| 5 | rapidvalidatecode | int | 0x28 | 0 |
| 6 | roleguidlist | List<ulong> | 0x30 | 0 (repeated) |
| 7 | rolenamelist | List<string> | 0x3A | 2 (repeated) |
| 8 | roleprofessionlist | List<int> | 0x40 | 0 (repeated) |
| 9 | rolelevellist | List<int> | 0x48 | 0 (repeated) |
| 10 | rolesexlist | List<int> | 0x50 | 0 (repeated) |
| 11 | rolehairvisuallist | List<int> | 0x58 | 0 (repeated) |
| 12 | rolefacevisuallist | List<int> | 0x60 | 0 (repeated) |
| 13 | roleweaponvisuallist | List<int> | 0x68 | 0 (repeated) |
| 14 | roletalismanvisuallist | List<int> | 0x70 | 0 (repeated) |
| 15 | rolebodyvisuallist | List<int> | 0x78 | 0 (repeated) |

The `GC_LOGIN_RET` constructor explicitly initializes the repeated role lists to empty lists. Therefore a minimal test response can set field 1 to zero and omit role entries; the client-side object still has empty role collections.

## Kotlin implementation

- `CgLoginDecoder` extracts account name (field 6) and token (field 7).
- `GcLoginRetPayload` builds a minimal successful response with result 0.
- `GameTcpServer` supports an opt-in local test login when `GAME_TCP_ALLOW_TEST_LOGIN=true` and the request includes non-empty account name and token.
- This path accepts a local test identity only. It does not validate official SDK tokens, subscriptions, or payments.

## Compatibility status

This is a login-response prototype, not a completed login flow. It returns an empty role list; role creation (23), role selection (24), scene entry (32/33), and gameplay handlers still need implementation and original-client testing.
