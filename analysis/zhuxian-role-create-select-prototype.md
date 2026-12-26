# Zhuxian 2.1198.0 role create/select protocol prototype

Target APK SHA-256: `4a3c83b11023d94032991f22af15d3aa84768156d221c68a82864a3a29e83a8f`.

## Request schemas

### CG_CREATE_ROLE — message ID 23

Serializer RVA `0x590b0c4`:

| Field | Name | Type | Tag |
|---:|---|---|---:|
| 1 | name | string | 0x0A |
| 2 | sex | int32 | 0x10 |
| 3 | profession | int32 | 0x18 |
| 4 | defaultHairVisual | int32 | 0x20 |
| 5 | defaultFaceVisual | int32 | 0x28 |
| 6 | defaultBodyVisual | int32 | 0x30 |
| 7 | activationCode | string | 0x3A |
| 8 | storyMode | int32 | 0x40 |
| 9 | agentAdParamId | string | 0x4A |
| 10 | agentAdParamChannel | string | 0x52 |
| 11 | packageName | string | 0x5A |
| 12 | ornamentVisible | bool | 0x60 |

### CG_SELECT_ROLE — message ID 24

Serializer RVA `0x590b85c`:

| Field | Name | Type | Tag |
|---:|---|---|---:|
| 1 | roleGuid | uint64 | 0x08 |
| 2 | agentAdParamId | string | 0x12 |
| 3 | agentAdParamChannel | string | 0x1A |
| 4 | packageName | string | 0x22 |

## Response schemas

### GC_CREATE_ROLE_RET — message ID 26

Deserializer confirms fields 1–9. The client handler reads `createResult` at object offset `0x14`; a zero value follows the success path.

| Field | Name | Type | Tag |
|---:|---|---|---:|
| 1 | createResult | int32 | 0x08 |
| 2 | name | string | 0x12 |
| 3 | sex | int32 | 0x18 |
| 4 | profession | int32 | 0x20 |
| 5 | guid | uint64 | 0x28 |
| 6 | hairVisual | int32 | 0x30 |
| 7 | faceVisual | int32 | 0x38 |
| 8 | bodyVisual | int32 | 0x40 |
| 9 | createRoleTime | int64 | 0x48 |

### GC_SELECT_ROLE_RET — message ID 25

| Field | Name | Type | Tag |
|---:|---|---|---:|
| 1 | result | int32 | 0x08 |
| 2 | playerGuid | uint64 | 0x10 |
| 3 | freezeMinute | int32 | 0x18 |
| 4 | freezeReason | int32 | 0x20 |
| 5 | startFreeze | int64 | 0x28 |

## Implemented in Kotlin

- Decodes the create-role and select-role requests.
- Generates a local role GUID and returns `GC_CREATE_ROLE_RET(createResult=0)`.
- Returns `GC_SELECT_ROLE_RET(result=0)` for a role belonging to the logged-in local test account.
- Includes saved in-memory roles in the parallel role lists of `GC_LOGIN_RET`.
- Uses the recovered XOR key for encrypted message IDs above 4.

The role store is in-memory only. The current test server limits each account to four roles and rejects duplicate names; these are local prototype rules, not claims about the official game's limits.

## Still missing

No `GC_ENTER_SCENE` response or scene bootstrap is implemented yet. A successful role selection is not proof that the client can enter a map. World IDs, scene class/instance values, initial player/NPC state, movement authority, persistence and multi-client world synchronization remain to be implemented and tested against the original client.
