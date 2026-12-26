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

## Server-list text format (run-28 disassembly)

The primary `LoginData.ServerListData.GetDataFormLine` parser calls `System.String.Split` with separator value `9` (ASCII horizontal tab) and requires at least seven columns. The field mapping is:

| Zero-based column | Meaning |
|---:|---|
| 0 | serverIndex (integer) |
| 1 | worldID (integer) |
| 2 | serverName |
| 3 | IPv4/primary ip |
| 4 | port (integer) |
| 5 | iconState (integer) |
| 6 | textState (integer) |

The `GetIPV6FormLine` parser uses a separate tab-delimited record with at least two columns: column 0 is the `serverIndex` and column 1 is the IPv6 address. It associates that IPv6 value with the matching server record. The metadata enum includes a distinct `SERVERLIST_IPV6` parsing state, and the string table contains the section marker `[serverlistipv6]`.

The server-list parser also declares separate sections for hot servers, normal servers, test servers, forced updates, recharge-ignore values, order-server data and other configuration. The exact source URL and local-file fallback are being checked in run 29.

## Server-list URL and local fallback path (run 29)

- `LoginData.get_StrLoginDataUrl` returns the `LoginData.m_strLoginDataUrl` static field (static-field offset `0xA0`).
- `LoginData.get_LoginDataLocalLen` returns `m_LoginDataLocalLen` (offset `0x98`); the `LoginData` static constructor initializes this length to `12`.
- The same static constructor assigns `m_strLoginDataUrl` from a separate global static string reference. The URL value itself is not a literal in the captured constructor range, so its exact runtime value and source remain unresolved.
- `PlatformHelper._getServerListPath` calls the Android platform bridge `AndroidHelper.platformHelper` using the `getServerListPath` operation. The string table also contains the suffix `/ServerList.txt`. This is a local server-list path/fallback mechanism, distinct from the remote `LoginDataUrl`.

The server-list acquisition URL is therefore still not a confirmed public endpoint. Do not substitute SDK development API hosts or the game-world TCP address for it.

## LoginDataUrl placeholder resolution (run 42)

The `LoginData.m_strLoginDataUrl` static source resolves through metadata literal record `0x2b00`, whose 8-byte value is `#{12387}`. This is a string-table placeholder, not a usable hostname or URL. The actual endpoint must be supplied/resolved by the game's runtime configuration path; no real login-list URL is confirmed by this literal. Do not use `#{12387}` as a URL or substitute the SDK development API domains.
