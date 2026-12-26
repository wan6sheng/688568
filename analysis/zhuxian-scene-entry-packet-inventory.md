# Zhuxian 2.1198.0 — scene-entry packet inventory

Source: `il2cpp/dump.cs` generated from the authorized APK artifact. This report records enum declarations only; it does not claim the packets' complete semantics or exact ordering on the wire.

## Newly confirmed message IDs around login and scene entry

| ID | Direction/name | Engineering significance |
|---:|---|---|
| 20 | `GC_SYNC_CHARLABEL` | Character-label synchronization |
| 21 | `CG_REQ_CHANGE_SCENE_TELEPORT` | Client requests scene teleport |
| 22 | `GC_LOGIN_QUEUE_STATUS` | Login queue status |
| 23 | `CG_CREATE_ROLE` | Create role |
| 24 | `CG_SELECT_ROLE` | Select role |
| 25 | `GC_SELECT_ROLE_RET` | Select-role response |
| 26 | `GC_CREATE_ROLE_RET` | Create-role response |
| 27 | `GC_NOTICE` | Server notice |
| 28 | `GC_DELETE_OBJ` | Delete world object |
| 29 | `GC_SYNC_TITLEINFO` | Title information |
| 30 | `CG_EQUIP_REFINE` | Equipment refine request |
| 31 | `GC_EQUIP_REFINE_RET` | Equipment refine response |
| 32 | `GC_ENTER_SCENE` | Server scene-entry message |
| 33 | `CG_ENTER_SCENE_OK` | Client scene-entry acknowledgement |
| 34 | `GC_CREATE_NPC` | Create NPC/world entity |
| 35 | `GC_CREATE_PLAYER` | Create player/world entity |
| 36 | `GC_UPDATE_TITLE` | Update title |
| 37 | `CG_CHANGE_TITLE` | Change title request |
| 38 | `GC_BROADCAST_CURTITLE` | Broadcast current title |
| 39 | `CG_LOCK_CURTITLE` | Lock title request |
| 40 | `GC_LOCK_CURTITLE` | Lock title response |

This adds an important scene-bootstrap clue: the enum explicitly includes a server scene-entry message (32), client acknowledgement (33), and server messages for creating NPC/player entities (34/35). It is reasonable to prioritize these payloads when reconstructing scene entry, but the enum alone does not prove the exact packet sequence.

## Native method RVAs recovered from dump.cs

- `PacketDispatcher.ReceivePacket(int, Stream)`: RVA `0x548AE48`, offset `0x5486E48`.
- `ProtoPacket.SendPacket()`: RVA `0x5496870`, offset `0x5492870`.
- `ProtoPacket.GetMessageID()` and `GetPacketArray()` are abstract virtual methods; concrete packet wrappers override them.
- `CG_LOGIN_PAK` is a concrete `ProtoPacket` wrapper. It holds a `CG_LOGIN` payload and overrides `GetMessageID()` and `GetPacketArray()`.

These RVAs are valid starting points for analysis in the matching `libil2cpp.so` from this exact APK build. They are not enough on their own to infer the socket framing. A disassembler must use the exact same binary and architecture.

## Revised implementation priorities

1. Recover the native body of `ProtoPacket.SendPacket()` and its callees to identify the actual game transport writer.
2. Recover `PacketDispatcher.ReceivePacket()` to identify how the outer message ID is mapped to payload deserialization.
3. Inspect payload declarations for IDs 32–35 and trace scene bootstrap.
4. Only after the frame and protobuf encoding are established, implement a compatible decoder/encoder.
5. Keep local test authentication separate from official SDK credentials; never manufacture official login tokens.

## Explicitly not established

- Whether IDs 32–35 always occur in this order.
- Whether scene packets are sent over the same connection as login.
- TCP framing, compression, encryption, checksum, byte order, socket host/port.
- Complete packet field numbers or serialized bytes.
