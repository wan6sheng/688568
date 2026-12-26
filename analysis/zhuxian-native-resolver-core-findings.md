# Zhuxian native resolver core — verified interpretation

Target: ARM64 `libil2cpp.so` extracted from the exact APK whose SHA-256 is `4a3c83b11023d94032991f22af15d3aa84768156d221c68a82864a3a29e83a8f`.

Evidence artifact: [workflow run 51908142619](https://github.com/wan6sheng/688568/actions/runs/51908142619), artifact `zhuxian-native-transport-analysis` (5,090,273 bytes).

## Important correction: this is Mono internal-call plumbing

The native string table contains these exact messages:

- `MonoPosixHelper.cpp(277) : Unsupported internal call for IL2CPP:CreateNLSocket - Not implemented`
- `MonoPosixHelper.cpp(284) : Unsupported internal call for IL2CPP:ReadEvents - Not implemented`
- `MonoPosixHelper.cpp(291) : Unsupported internal call for IL2CPP:CloseNLSocket - Not implemented`

The wrapper exports route through a shared name-based resolver at RVA `0x833c558`, with small stubs at `0x833cdb8` onward. The resolver's structure and these diagnostic strings identify this path as Unity/Mono internal-call compatibility machinery, not evidence that the game has a custom native socket implementation.

The wrapper names `CreateNLSocket`, `ReadEvents`, and `CloseNLSocket` therefore must not be treated as confirmed working socket APIs in this IL2CPP build. The embedded diagnostic explicitly labels these internal calls unsupported/not implemented.

## What the stream callbacks do and do not prove

The extracted callbacks at `0x8352814` and `0x83562a0` operate on state/context objects and indirect function tables. The write callback validates a small operation selector (values above 5 are rejected) and dispatches through context fields. The read callback similarly validates and traverses a stream state object.

The callbacks do not directly call the imported libc networking PLT entries in the inspected ranges. The 4096-byte staging buffer belongs to the stream wrapper and is not a confirmed network packet size or frame prefix.

## Confirmed / unresolved

**Confirmed**
- Unity IL2CPP binary includes MonoPosixHelper diagnostic strings for three unsupported internal calls.
- Name-based internal-call resolver code is present.
- Stream read/write paths use indirect callbacks and context state.
- Native networking symbols are imported by the binary, but the reviewed wrapper path does not establish which game path invokes them.

**Unresolved**
- Which concrete game call sites use the imported `socket/connect/send/recv*` functions.
- Whether game traffic is routed through Unity's managed socket implementation, a different native library, or another transport layer.
- Server endpoint, TCP/UDP selection, framing, compression/encryption order, and packet boundaries.

This finding supersedes any earlier implication that `CreateNLSocket` itself proves a usable native game socket. No transport endpoint or framing format is claimed.
