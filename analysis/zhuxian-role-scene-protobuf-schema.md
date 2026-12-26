# Zhuxian 2.1198.0 role and scene packet schema (static recovery)

Target APK SHA-256: `4a3c83b11023d94032991f22af15d3aa84768156d221c68a82864a3a29e83a8f`.

Evidence: run 25 ARM64 disassembly artifact `zhuxian-native-transport-analysis` (artifact ID `17897248891`) and matching IL2CPP `dump.cs` TypeDefIndex declarations.

## Client role creation — CG_CREATE_ROLE (message ID 23)

Serializer RVA `0x590b0c4`:

| Field | Name | Type | Tag | Wire |
|---:|---|---|---:|---|
| 1 | name | string | 0x0A | 2 |
| 2 | sex | int | 0x10 | 0 |
| 3 | profession | int | 0x18 | 0 |
| 4 | defaulthairvisual | int | 0x20 | 0 |
| 5 | defaultfacevisual | int | 0x28 | 0 |
| 6 | defaultbodyvisual | int | 0x30 | 0 |
| 7 | activationcode | string | 0x3A | 2 |
| 8 | storymode | int | 0x40 | 0 |
| 9 | agentAdParamId | string | 0x4A | 2 |
| 10 | agentAdParamChannel | string | 0x52 | 2 |
| 11 | packagename | string | 0x5A | 2 |
| 12 | ornamentVisible | bool | 0x60 | 0 |

## Client role selection — CG_SELECT_ROLE (message ID 24)

Serializer RVA `0x590b85c`:

| Field | Name | Type | Tag | Wire |
|---:|---|---|---:|---|
| 1 | roleguid | ulong | 0x08 | 0 |
| 2 | agentAdParamId | string | 0x12 | 2 |
| 3 | agentAdParamChannel | string | 0x1A | 2 |
| 4 | packagename | string | 0x22 | 2 |

## Role selection response — GC_SELECT_ROLE_RET (message ID 25)

Deserializer RVA `0x590bd88`; tags observed in its dispatch comparisons:

| Field | Name | Type | Tag | Wire |
|---:|---|---|---:|---|
| 1 | result | int | 0x08 | 0 |
| 2 | playerGuid | ulong | 0x10 | 0 |
| 3 | freezeminute | int | 0x18 | 0 |
| 4 | freezereason | int | 0x20 | 0 |
| 5 | startfreeze | long | 0x28 | 0 |

## Role creation response — GC_CREATE_ROLE_RET (message ID 26)

Deserializer RVA `0x590c4a0`; tags observed in its dispatch comparisons:

| Field | Name | Type | Tag | Wire |
|---:|---|---|---:|---|
| 1 | createresult | int | 0x08 | 0 |
| 2 | name | string | 0x12 | 2 |
| 3 | sex | int | 0x18 | 0 |
| 4 | profession | int | 0x20 | 0 |
| 5 | guid | ulong | 0x28 | 0 |
| 6 | hairvisual | int | 0x30 | 0 |
| 7 | facevisual | int | 0x38 | 0 |
| 8 | bodyvisual | int | 0x40 | 0 |
| 9 | createroletime | long | 0x48 | 0 |

## Scene entry — GC_ENTER_SCENE (message ID 32)

Deserializer RVA `0x590effc`; tag comparisons and matching metadata declarations:

| Field | Name | Type | Tag | Wire |
|---:|---|---|---:|---|
| 1 | sceneclass | int | 0x08 | 0 |
| 2 | sceneinst | int | 0x10 | 0 |
| 3 | sceneinstcount | int | 0x18 | 0 |
| 4 | sceneactivation | List<int> | 0x20 | 0 |
| 5 | mainplayerserverid | int | 0x28 | 0 |
| 6 | posX | float | 0x35 | 5 (fixed32) |
| 7 | posZ | float | 0x3D | 5 (fixed32) |
| 8 | posY | float | 0x45 | 5 (fixed32) |
| 9 | createroletime | long | 0x48 | 0 |
| 10 | shenwutier | int | 0x50 | 0 |
| 11 | serverversion | string | 0x5A | 2 |
| 12 | servercompilerdatetime | string | 0x62 | 2 |
| 13 | worldbossLevel | int | 0x68 | 0 |

## Client scene-ready acknowledgement — CG_ENTER_SCENE_OK (message ID 33)

Serializer RVA `0x590fcf8`; tags recovered from the wider run-26 disassembly context:

| Field | Name | Type | Tag | Wire |
|---:|---|---|---:|---|
| 1 | isOK | int | 0x08 | 0 |
| 2 | OKCount | int | 0x10 | 0 |
| 3 | noticetip | string | 0x1A | 2 |
| 4 | noticecon | string | 0x22 | 2 |
| 5 | restype | string | 0x2A | 2 |
| 6 | ressubtype | string | 0x32 | 2 |
| 7 | resData | int | 0x38 | 0 |
| 8 | resVersion | int | 0x40 | 0 |

## Remaining uncertainty

- The later scene payloads, resource-download handshake and all mandatory server-to-client world bootstrap packets remain to be mapped.
- Message IDs 23–26 are above 4 and therefore pass through the client's XOR transform. The actual runtime XOR key remains unresolved, so these payload schemas do not yet produce client-usable encrypted packets.
- Role creation and selection result semantics, role persistence, server IDs, map bootstrap, and subsequent scene packets are not implemented or verified.
- These findings recover client packet structure; they do not prove that a compatible server can authenticate or enter the world.

## NPC spawn — GC_CREATE_NPC (message ID 34)

Deserializer RVA `0x5913620`; all seven declared fields have corresponding tag comparisons in the captured method:

| Field | Name | Type | Tag | Wire |
|---:|---|---|---:|---|
| 1 | charBaseAttr | `_CHARBASEATTR` | 0x0A | 2 |
| 2 | isBorn | bool | 0x10 | 0 |
| 3 | NpcTitle | string | 0x1A | 2 |
| 4 | huntdragonscore | int | 0x20 | 0 |
| 5 | borntime | int | 0x28 | 0 |
| 6 | behaviorid | int | 0x30 | 0 |
| 7 | curbehaviorstate | int | 0x38 | 0 |

## Player spawn — GC_CREATE_PLAYER (message ID 35), first 15 fields

Deserializer RVA `0x59174d8`; the first 15 tag comparisons map to these metadata fields:

| Field | Name | Type | Tag | Wire |
|---:|---|---|---:|---|
| 1 | charBaseAttr | `_CHARBASEATTR` | 0x0A | 2 |
| 2 | sceneInst | int | 0x10 | 0 |
| 3 | sceneClass | int | 0x18 | 0 |
| 4 | guid | ulong | 0x20 | 0 |
| 5 | curProfession | int | 0x28 | 0 |
| 6 | titlename | string | 0x32 | 2 |
| 7 | MountID | int | 0x38 | 0 |
| 8 | CurTitleID | int | 0x40 | 0 |
| 9 | GuildGuid | ulong | 0x48 | 0 |
| 10 | SexType | int | 0x50 | 0 |
| 11 | BodyVisualId | int | 0x58 | 0 |
| 12 | WeaponVisualId | int | 0x60 | 0 |
| 13 | TalismanVisualId | int | 0x68 | 0 |
| 14 | FaceVisualId | int | 0x70 | 0 |
| 15 | interactState | int | 0x78 | 0 |

The full player message declares many more attributes, including VIP level/cost level, title, team, guild, duel and appearance fields. They are not all mapped in this first-field table. The nested `_CHARBASEATTR` carries core spawn state such as server ID, data ID, position, name, facing direction, movement speed, level and HP/MP; its tag map is the next extraction target.

## Nested character base attributes — _CHARBASEATTR

The run-27 artifact confirms the nested base-attribute serializer at RVA `0x5912138` and deserializer at RVA `0x5910800`. This is the shared spawn-state object inside both `GC_CREATE_PLAYER` and `GC_CREATE_NPC`.

| Field | Name | Type | Tag | Wire |
|---:|---|---|---:|---|
| 1 | serverId | int | 0x08 | 0 |
| 2 | dataId | int | 0x10 | 0 |
| 3 | posX | float | 0x1D | 5 (fixed32) |
| 4 | posZ | float | 0x25 | 5 (fixed32) |
| 5 | curforce | int | 0x28 | 0 |
| 6 | name | string | 0x32 | 2 |
| 7 | facedir | float | 0x3D | 5 (fixed32) |
| 8 | isDie | bool | 0x40 | 0 |
| 9 | movespeed | float | 0x4D | 5 (fixed32) |
| 10 | curLevel | int | 0x50 | 0 |
| 11 | curHp | int | 0x58 | 0 |
| 12 | curMp | int | 0x60 | 0 |
| 13 | curXP | int | 0x68 | 0 |
| 14 | MaxHp | int | 0x70 | 0 |
| 15 | MaxMp | int | 0x78 | 0 |
| 16 | MaxXp | int | 0x80 | 0 |
| 17 | stealthLeve | int | 0x88 | 0 |
| 18 | flystat | bool | 0x90 | 0 |
| 19 | height | float | 0x9D | 5 (fixed32) |
| 20 | bindparent | int | 0xA0 | 0 |
| 21 | bindchildren | List<int> | 0xA8 | 0 (repeated) |
| 22 | isInCombat | bool | 0xB0 | 0 |
| 23 | showCombat | int | 0xB8 | 0 |
| 24 | effectId | List<int> | 0xC0 | 0 (repeated) |
| 25 | inhalfstealth | bool | 0xC8 | 0 |
| 26 | tussockid | int | 0xD0 | 0 |
| 27 | tussockinsighttime | int | 0xD8 | 0 |
| 28 | infakestealth | bool | 0xE0 | 0 |
| 29 | materialId | List<int> | 0xE8 | 0 (repeated) |
| 30 | posY | float | 0xF5 | 5 (fixed32) |
| 31 | canbeselebyimpact | bool | 0xF8 | 0 |

The nested message now exposes the core spawn attributes required to represent a visible character: server ID, data ID, name, position (X/Z/Y), facing, movement speed, level and HP/MP. Fields 32 onward exist in the metadata declaration but are not claimed as mapped by this first serializer pass.
