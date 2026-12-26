# Native socket call-site interpretation — round 11

Target: ARM64 `libil2cpp.so` from the pinned APK SHA-256 `4a3c83b11023d94032991f22af15d3aa84768156d221c68a82864a3a29e83a8f`.

Evidence: [round 11 workflow](https://github.com/wan6sheng/688568/actions/runs/51908360445), artifact `zhuxian-native-transport-analysis`.

## Strongly supported interpretation

The call-site cluster around `0x82ec200–0x82ed800` implements low-level socket and address operations:

- `0x82ec2f8`: `getaddrinfo`, followed by IPv4/IPv6 address handling with `inet_ntop`, `inet_pton`, and `getnameinfo`.
- `0x82ec9e4`, `0x82eca58`: socket creation paths.
- `0x82ecdb4`: `connect`.
- `0x82ed44c`: `recvfrom`.
- `0x82ed518`: `send`.
- `0x82ed60c`: `sendmsg`.
- `0x82ed72c`: `recvmsg`.
- `0x82ecb40` onward: descriptor flag operations through `fcntl`.
- `0x82ecbb4` onward: a socket bind path through `bind`.

The functions operate on socket descriptor/context structures, resolve addresses and invoke the POSIX API. This is consistent with a managed/native socket abstraction such as the Unity/Mono platform networking layer. It is **not yet** linked to `ProtoPacket.SendPacket` or the game's message dispatcher.

A separate function at `0x82ee5f0` creates a datagram socket and uses ioctl requests `0x8912` and `0x8913` with 1024-byte storage and interface-name/flag fields. Those request values correspond to interface enumeration/configuration operations, so this path is best treated as local network-interface discovery rather than game traffic.

## Important corrections

- The immediate value `10042` (`0x273a`) is written into an error/status field on failure in two helper paths. It is **not evidence of a server port**.
- Socket creation arguments are partly derived from a family mapping table and caller-supplied type/protocol values. A single call site cannot establish that the game's primary transport is TCP or UDP.
- The 1024-byte interface buffer and 4 KiB stream staging buffer are implementation buffers, not packet sizes.

## Confirmed vs pending

**Confirmed:** native POSIX socket abstraction code exists; direct calls to DNS, socket, connect, poll, send/receive, bind and descriptor APIs are present. A distinct ioctl-based network-interface enumeration path is also present.

**Pending:** exact call chain from game packet serializer/dispatcher into this socket layer; game server hostname/address and port; whether game traffic uses TCP or UDP; framing, compression, and encryption.

The next analysis pass will trace references to the socket abstraction entry points and inspect nearby managed/runtime metadata to determine whether this is generic Mono networking or the game's transport adapter.
