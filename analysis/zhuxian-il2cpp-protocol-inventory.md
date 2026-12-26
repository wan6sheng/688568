# Zhuxian Android 2.1198.0 — IL2CPP protocol inventory

Target APK: `com.wanmei.zhuxian.laohu`, version `2.1198.0` (versionCode `211980`).

## Evidence and extraction

- APK SHA-256: `4a3c83b11023d94032991f22af15d3aa84768156d221c68a82864a3a29e83a8f`.
- Unity IL2CPP native library: `lib/arm64-v8a/libil2cpp.so` (147,380,352 bytes).
- Metadata: `assets/bin/Data/Managed/Metadata/global-metadata.dat` (38,945,676 bytes).
- Il2CppDumper recognized metadata version 31, found CodeRegistration and MetadataRegistration, and generated `dump.cs`, `script.json`, `il2cpp.h`, and DummyDll assemblies. It printed a protection warning but completed the dump; the first automation attempt only failed at the tool's final interactive key prompt. A pseudo-terminal rerun completed successfully.

## Confirmed client-side login progression

The IL2CPP type `UserBehivior` contains these named milestones:

1. `04_AskServerList`
2. `06_SDKlogin`
3. `07_SDKGetToken`
4. `08_VerifyToken`
5. `09_FinishVerifyToken`
6. `10_EnterRoleWindow`
7. `11_ClickEnterGame`
8. `12_EnterFirstScene`
9. `13_EnterMainCity`

This confirms distinct server-list, SDK-login/token, token-validation, role-selection and scene-entry stages. It does not reveal the actual server-list URL or prove that the SDK token can be replaced with a local credential.

## Confirmed packet/protobuf layer

- `PacketDispatcher.ReceivePacket(int messageID, Stream packetData)`
- `ProtoPacket.GetMessageID()`
- `ProtoPacket.GetPacketArray()`
- `ProtoPacket.SendPacket()`
- Packet payload classes are under namespace `ProtobufPacket` and expose generated `Serialize`, `SerializeToBytes`, or `Deserialize` methods.

| Message ID | Direction/name | Evidence |
|---:|---|---|
| 1 | CG_LOGIN | Client login packet |
| 2 | GC_LOGIN_RET | Login result and role-list response |
| 3 | XX_REQUEST_HEARTBEAT | Heartbeat request |
| 4 | XX_RESPONSE_HEARTBEAT | Heartbeat response |
| 23 | CG_CREATE_ROLE | Create-role request |
| 24 | CG_SELECT_ROLE | Select-role request |
| 25 | GC_SELECT_ROLE_RET | Select-role response |
| 26 | GC_CREATE_ROLE_RET | Create-role response |
| 79 | CG_MOVE | Client movement |
| 80 | GC_MOVE | Server movement update |

### Key payload fields recovered from metadata

- `CG_LOGIN`: logintype, gameversion, programversion, forceenter, maxpacketid, accountname, token, bios, bimac, rapidvalidatecode, autoselectroleguid, onepushid, accountactivation, mediaid, phonemodel, mumu, devicetype.
- `GC_LOGIN_RET`: result, validation failure codes/messages, role GUID/name/profession/level/sex lists, appearance lists, world/battle-world state and other server flags.
- `CG_CREATE_ROLE`: name, sex, profession, default hair/face/body visuals, activation code, story mode, package and advertising metadata.
- `CG_SELECT_ROLE`: roleguid, package and advertising metadata.
- `CG_MOVE`: posx, posz, ismoving, height, posy, version, facedir.
- `GC_MOVE`: serverid, position count/serials, position arrays and current position fields.

## What is not yet established

- The TCP framing/header format and socket connection implementation.
- The authoritative server-list endpoint and game-world host/port.
- Protobuf field numbers/wire encoding for the login and role messages.
- Token-validation semantics and any server-side signatures/encryption.
- The full initial-scene bootstrap sequence and data dependencies.

Therefore this is a protocol inventory, not a working private server. The current Kotlin WebSocket prototype is still a separate test transport and is not compatible with this game's packet protocol. The next engineering milestone is to document the transport framing and protobuf schema from the client implementation, then implement a clearly isolated local test login/role flow without impersonating the official account/payment service.
