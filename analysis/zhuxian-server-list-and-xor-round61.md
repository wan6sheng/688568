# Zhuxian transport and server-list findings — round 61

Target: the user-supplied Android APK, analyzed statically from its ARM64 IL2CPP binary and packaged assets.

## Confirmed findings

1. The APK contains two concrete server-list assets:
   - `assets/ServerList.txt` (10,729 bytes)
   - `assets/ServerList_Reset.txt` (2,740 bytes)
   The extracted candidate copies are preserved in the round-61 Actions artifact under `serverlist-candidates/`.

2. The normal server-list format is documented inline in the asset. Its columns are:
   `serverid, worldid, name, ip, port, stateIcon, StateText`, followed by optional display/open-time fields. The file also has separate `serverlistipv6`, `testlist`, `forceupdate`, `rechargeIgnore`, and `otherconfig` sections.

3. The normal list contains an explicit local-development entry:
   `serverid=0, worldid=9999, name=本机, ip=127.0.0.1, port=3341`.
   This is a strong, directly extracted local endpoint candidate for a controlled local test. Static extraction does not prove that the current client build will display or accept it in every channel/version configuration.

4. The same asset contains many historical public/test server entries. These are configuration data embedded in this APK, not evidence that those servers are currently online, authorized for testing, or compatible with this client build. Do not treat the listed addresses as a verified live server directory.

5. `otherconfig` includes `LoginDataSyncTime=60` and a legacy `LoginDataUrl` value. The latter is a character-info synchronization endpoint, not the MMORPG game socket endpoint. The game-server endpoints are represented separately in the server-list rows.

6. The line parser in IL2CPP validates and reads multiple tab-separated fields from each server-list row, including server/world identifiers and endpoint fields. This corroborates the asset's documented column layout.

7. The round-61 artifact includes the game-owned transport and packet-processing disassemblies, plus the `XorCrypto` initialization and static-data analysis. The current static pass has **not** recovered a trustworthy plaintext XOR key: metadata-usage candidates tested against the global-metadata literal table were out of range, and the static-assignment xref scan did not establish a definitive key source. The earlier conclusion that the payload uses a repeating-key XOR remains a code-path observation, not a recovered key.

## Still unconfirmed

- Which server-list asset is selected at runtime for this exact channel/build, and whether remote configuration replaces it.
- Whether the local `127.0.0.1:3341` row is enabled in the user's runtime path.
- Exact socket connect callsite-to-`NetworkLogic` binding and full send/receive call graph.
- The XOR key bytes and initialization source.
- Complete outbound/inbound frame semantics, including length byte order and message-ID byte order.
- Authentication/token validation behavior and any server-side handshake requirements.

## Next analysis

1. Trace the server-list asset loader and selection conditions to the runtime connect call.
2. Recover the exact packet framing from the send and receive paths, independently confirming byte order and length semantics.
3. Resolve the `XorCrypto` static field initialization using the actual IL2CPP metadata registration and field offsets, rather than assuming candidate metadata tokens are string-literal indexes.
4. Implement a minimal isolated protocol test harness only after the above fields are confirmed. Keep authentication, VIP, coins, and payments on test-only identities and never fabricate official login or purchase success.

## Reproducibility

- Workflow run: https://github.com/wan6sheng/688568/actions/runs/51940236619
- Artifact: `zhuxian-native-transport-analysis`
- Artifact SHA-256: `3c1fbd4153c173ca12248e29d9ac4b01c4e78346a9126d6df4a18199c36af465`
- APK SHA-256: `4a3c83b11023d94032991f22af15d3aa84768156d221c68a82864a3a29e83a8f`
