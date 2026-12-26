# Zhuxian 2.1198.0 — scene bootstrap payload fields

Source: `il2cpp/dump.cs` in the Il2CppDumper artifact for APK SHA-256 `4a3c83b11023d94032991f22af15d3aa84768156d221c68a82864a3a29e83a8f`.

The declarations below are recovered CLR fields and presence flags. They are not protobuf field numbers.

## GC_ENTER_SCENE (server → client, message ID 32)

Recovered data fields:

- `sceneclass:int`
- `sceneinst:int`
- `sceneinstcount:int`
- `sceneactivation:List<int>`
- `mainplayerserverid:int`
- `posX:float`, `posZ:float`, `posY:float`
- `createroletime:long`
- `shenwutier:int`
- `serverversion:string`
- `servercompilerdatetime:string`
- `worldbossLevel:int`

Every data field has a corresponding `m_isHave_...` presence flag in the generated class. This is consistent with optional-field presence tracking in the generated protobuf implementation.

## CG_ENTER_SCENE_OK (client → server, message ID 33)

Recovered data fields:

- `isOK:int`
- `OKCount:int`
- `noticetip:string`
- `noticecon:string`
- `restype:string`
- `ressubtype:string`
- `resData:int`
- `resVersion:int`

This is more than a bare acknowledgement: the client can also report resource type/subtype and version-related data.

## GC_CREATE_NPC (server → client, message ID 34)

Recovered data fields:

- `charBaseAttr:_CHARBASEATTR`
- `isBorn:bool`
- `NpcTitle:string`
- `huntdragonscore:int`
- `borntime:int`
- `behaviorid:int`
- `curbehaviorstate:int`

## GC_CREATE_PLAYER (server → client, message ID 35)

Confirmed core fields include:

- Identity/scene: `charBaseAttr:_CHARBASEATTR`, `sceneInst:int`, `sceneClass:int`, `guid:ulong`, `worldId:int`.
- Role: `curProfession:int`, `titlename:string`, `SexType:int`.
- Appearance: `BodyVisualId:int`, `WeaponVisualId:int`, `TalismanVisualId:int`, `FaceVisualId:int`, `HairVisualId:int`, `WeaponRefineVisual:int`, `WeaponPolishVisual:int`, `BodyColorEffectVisual:int`.
- Social/combat state: guild/family/team identifiers, follow state, PK state/value, interaction state/type/partner, duel flags, PvP audience flags.
- Progression/display: `VipLevel:int`, `VipCostLevel:int`, `CurTitleID:int`, `MountID:int`, `CombatEffect:int`, `aptheosistype:int`.

The appearance and social/combat fields are extensive; a placeholder player-create packet with only GUID and coordinates will not be a faithful scene entity.

## Important VIP interpretation

`GC_CREATE_PLAYER` includes `VipLevel` and `VipCostLevel` as fields describing the player entity displayed in the scene. This establishes that VIP-related display data is replicated to clients. It does **not** establish the authoritative VIP purchase/entitlement validation path, nor that changing these display fields grants paid benefits.

## Serialization entry points

- `GC_ENTER_SCENE`: `Deserialize` at RVA `0x590EFFC` and `0x590F0DC`; length-delimited variants at `0x590F5C8` and `0x590F620`.
- `GC_CREATE_NPC`: `Deserialize` at RVA `0x591354C` and `0x59135B0`; length-delimited variants at `0x591388C` and `0x59138E8`.
- `GC_CREATE_PLAYER`: `Deserialize` at RVA `0x59174D8` and `0x5917630`; length-delimited variants at `0x59193E0` and `0x5919438`.
- `CG_ENTER_SCENE_OK`: `SerializeToBytes` at RVA `0x59100F8`.

These native RVAs can be used as precise starting points for the serializer implementation in the matching ARM64 binary. The method bodies, not field offsets, must be examined to recover protobuf tag numbers and wire types.

## Practical consequence for private-server scope

The minimum scene bootstrap is larger than a login response: it needs a valid `GC_ENTER_SCENE`, client `CG_ENTER_SCENE_OK` handling, world/scene identity, player base attributes, and entity creation updates. The client may then request or expect additional resource, NPC, player, environment, and state packets. Exact order and required-field combinations remain unverified until the receive handlers and serializer code are traced.
