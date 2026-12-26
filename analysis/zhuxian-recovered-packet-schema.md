# Zhuxian 2.1198.0 — recovered packet schema (second pass)

Source: Il2CppDumper output from the authorized APK artifact `zhuxian-il2cpp-dump.zip`.
APK SHA-256: `4a3c83b11023d94032991f22af15d3aa84768156d221c68a82864a3a29e83a8f`.
Dump path: `il2cpp/dump.cs`; generated assembly: `il2cpp/DummyDll/Game.Generated.Protocol.dll`.

## Confirmed message IDs

The `MessageID` enum in `dump.cs` explicitly assigns:

| ID | Packet |
|---:|---|
| 1 | `PACKETID_CG_LOGIN` |
| 2 | `PACKETID_GC_LOGIN_RET` |
| 23 | `PACKETID_CG_CREATE_ROLE` |
| 24 | `PACKETID_CG_SELECT_ROLE` |
| 79 | `PACKETID_CG_MOVE` |
| 80 | `PACKETID_GC_MOVE` |

The generated packet wrapper classes are also present: `CG_LOGIN_PAK`, `CG_CREATE_ROLE_PAK`, `CG_SELECT_ROLE_PAK`, and `CG_MOVE_PAK`. Each derives from `ProtoPacket`, exposes `GetMessageID()` and `GetPacketArray()`, and holds the corresponding `ProtobufPacket` payload object. This confirms the packet-ID dispatch layer is distinct from the protobuf payload serializer.

## Recovered payload field names and CLR types

These are declarations recovered from IL2CPP metadata. They are useful schema evidence, but **are not protobuf field numbers**.

### CG_LOGIN (client → server, ID 1)

`logintype:int`, `gameversion:int`, `programversion:int`, `forceenter:bool`, `maxpacketid:int`, `accountname:string`, `token:string`, `bios:int`, `bimac:string`, `rapidvalidatecode:int`, `autoselectroleguid:ulong`, `onepushid:string`, `accountactivation:string`, `mediaid:int`, `phonemodel:string`, `mumu:bool`, `devicetype:int`.

The type includes static `Serialize(Stream, CG_LOGIN)` and `SerializeToBytes(CG_LOGIN)` methods.

### GC_LOGIN_RET (server → client, ID 2)

- Status: `result:int`, `validateprocessfailcode:int`, `validatefailcode:int`, `validatefailmsg:string`, `rapidvalidatecode:int`.
- Role arrays: `roleguidlist:List<ulong>`, `rolenamelist:List<string>`, `roleprofessionlist:List<int>`, `rolelevellist:List<int>`, `rolesexlist:List<int>`.
- Appearance arrays: `rolehairvisuallist:List<int>`, `rolefacevisuallist:List<int>`, `roleweaponvisuallist:List<int>`, `roletalismanvisuallist:List<int>`, `rolebodyvisuallist:List<int>`, `roleweaponrefinevisuallist:List<int>`, `roleweaponpolishvisuallist:List<int>`, `rolebodycoloreffectvisual:List<int>`, `rolehHairColorId:List<int>`, `roleornamentheadlist:List<int>`, `roleornamentbacklist:List<int>`, `roleornamentwaistlist:List<int>`.
- World/session flags: `isinbigworld:bool`, `isconnectbigworld:bool`, `realworldid:int`, `isinbattleworld:bool`, `isconnectbattleworld:bool`, `isinhallworld:bool`, `isincrossworld:bool`, `nowworldid:int`, `isguildevent:bool`.
- Other fields include `createfirstroledependentactivation:bool`, `platformrestrictnotice:string`, `guildmaxmembernumtype:int`, `istestserver:bool`, `isresetserver:bool`, `opentspromote:bool`, `deletetimelist:List<long>`, `vipcostlist:List<long>`, `rolecreatetimelist:List<long>`, `fashiondyescheme:List<_DYE_SCHEME>`, `roleunfreezetime:List<long>`, `hairdyescheme:List<_DYE_SCHEME>`, `isskipshoudeng:bool`, `bodyshapetype:List<int>`, `ornamentHairList:List<int>`, `ornamentFaceList:List<int>`, `ornamentStrapsList:List<int>`, `ornamentTailList:List<int>`, `ornamentAroundList:List<int>`, `ornamentSet:List<_ORNAMENT_SET_PLAYER_DATA>`, `fashiondecalscheme:List<_DECAL_SCHEME>`, `rolelastlogouttime:List<long>`, `FashionHide:List<_FASHIONHIDE>`, `isxqserver:bool`.

The result enum explicitly defines `SUCCESS=0` and failure states including validation failure, role-list read failure, already logged in, queue full, force-enter required, packet mismatch, version mismatch, GM-only, IP whitelist limit, platform restriction, and PC-client restriction.

### CG_CREATE_ROLE (client → server, ID 23)

`name:string`, `sex:int`, `profession:int`, `defaulthairvisual:int`, `defaultfacevisual:int`, `defaultbodyvisual:int`, `activationcode:string`, `storymode:int`, `agentAdParamId:string`, `agentAdParamChannel:string`, `packagename:string`, `ornamentVisible:bool`.

### CG_SELECT_ROLE (client → server, ID 24)

`roleguid:ulong`, `agentAdParamId:string`, `agentAdParamChannel:string`, `packagename:string`.

### CG_MOVE (client → server, ID 79)

`posx:float`, `posz:float`, `ismoving:int`, `height:float`, `posy:float`, `version:int`, `facedir:float`.

### GC_MOVE (server → client, ID 80)

`serverid:int`, `poscount:int`, `posserial:List<int>`, `posx:List<float>`, `posz:List<float>`, `height:List<float>`, `curposx:float`, `curposz:float`, `curposserial:int`, `posy:List<float>`, `curposy:float`.

The server movement packet therefore carries batched entity position data, not just a single x/y coordinate.

## What this pass adds

1. It confirms exact CLR field types for the six key payloads above.
2. It confirms that login response includes parallel role/appearance lists and multiple world-state flags, so a simplistic response containing only a success boolean and one role will be incomplete.
3. It confirms `vipcostlist` exists in the login response schema. This is a client-visible cost/config list, **not proof of VIP ownership or an authoritative VIP entitlement check**.
4. It confirms packet wrapper classes and the generated serializer/deserializer entry points exist.

## Still unverified — do not implement by guessing

- Protobuf field numbers and wire types: not present in these field declarations. They must be recovered from serializer method bodies / native code or another authoritative schema.
- Outer TCP frame layout, byte order, packet length encoding, encryption/compression, and socket handshake.
- Actual server-list source and world-server host/port.
- The exact meaning and validation of SDK token fields. This project will use a separately defined local test-account flow rather than forge official tokens.
- Scene-entry bootstrap and required initial synchronization packets.
- Whether the client can be configured to use a custom endpoint without official SDK checks.

## Next engineering gate

Before claiming compatibility, implement a transport decoder only after the frame format is established, then test it against captured/known client packet bytes. Next implement local test-account login + role-list/create/select on a separate test endpoint, and only then movement/scene synchronization. Do not present the existing WebSocket room prototype as an original-game private server.
