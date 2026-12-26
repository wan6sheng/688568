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
