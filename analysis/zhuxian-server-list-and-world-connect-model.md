# Zhuxian 2.1198.0 server-list and world-connect model (metadata-confirmed)

Target APK SHA-256: `4a3c83b11023d94032991f22af15d3aa84768156d221c68a82864a3a29e83a8f`.

## Confirmed client-side server-list model

The IL2CPP metadata declares `LoginData.ServerListData` with these fields:

| Field | Type |
|---|---|
| serverIndex | int |
| worldID | int |
| serverName | string |
| ip | string |
| ipv6 | string |
| port | int |
| iconState | int |
| textState | int |

The class has `GetDataFormLine(string)` and `GetIPV6FormLine(string)` parsing methods. `LoginData` also has `InitServerList(string serverListTxt)`, test-server list parsing, reset-server list state, and separate IPv6 server-list handling.

## Confirmed world connection model

`ReconnectTipController` maintains separate IP/IPv6/port fields for:
- big world;
- battle world;
- hall world;
- cross world.

It exposes separate `ShowBigWorldConnect`, `ShowBattleWorldConnect`, `ShowHallWorldConnect`, and `ShowCrossWorldConnect` entry points, plus `ConnectToBigWorld(ip, port, ipv6)`.

`NetworkLogic.Connect(string strIP, int port, ...)` is the game-owned network connection entry point and `SocketAPI.Connect(ip, port)` is the underlying game socket wrapper.

## What this means

There is no single hard-coded production game port established by the client metadata. The game obtains a server-list record, selects a world type, and passes that record's IP/port into the network connection path. The earlier `apidev.laohu.com` and logging domains are not confirmed as the game-world socket endpoint.

## Next extraction targets

Run 28/29 disassembly is being used to verify:
1. exact server-list line format and delimiters;
2. where `LoginData.m_strLoginDataUrl` is populated;
3. how the selected server record is passed into `ReconnectTipController`;
4. whether world IP/port values are rewritten by an intermediary or used directly.

Until those paths are checked, do not hardcode an IP, port, or a guessed local redirection endpoint.
