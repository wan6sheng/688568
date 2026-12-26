# Zhuxian endpoint capture dispatch callers — round 68

## Scope
Static ARM64 disassembly of the exact APK's IL2CPP image. This report follows the call chain identified in round 67:
`0x46f98e4 -> 0x46f99b0 -> endpoint capture object -> 0x4c5a744 -> SocketAPI.Connect`.

## Confirmed findings

1. A full app-code-index search found two direct tail-branch call sites to `0x46f98e4`:
   - `0x41bf644`
   - `0x41c0eb0`
   This corrects the earlier narrow caller-index result: the constructor dispatch was not caller-less.

2. At `0x41bf644`, immediately before the tail branch:
   - `x0 = x24`
   - `x1 = x21`
   - `w2 = w19`
   - `x3 = x23`
   - `x4 = 0`
   The `x1/w2` endpoint-like values are therefore forwarded from registers held by the containing routine; this callsite alone does not establish their original source.

3. At `0x41c0eb0`, immediately before the tail branch:
   - `x0 = x22`
   - `x1 = x21`
   - `w2 = w20`
   - `x3 = x23`
   - `x4 = 0`
   Again, the address/port-like arguments are forwarded from local saved registers.

4. Within `0x46f98e4`, the values are moved into `x21` and `w20`, then passed to `0x46f99b0` as `x1/w2`. Round 67 already established that `0x46f99b0` stores these values at capture-object offsets `+0x20` and `+0x28`; the object is later read by `0x46fa038` and forwarded to the endpoint writer `0x4c5a744`.

## Not yet established

- The containing routines' complete incoming argument sources and method identities.
- Whether either forwarded address/port pair originates from the parsed bundled `ServerList.txt`, `ServerList_Reset.txt`, a remotely supplied list, or another configuration path.
- Whether the local candidate `127.0.0.1:3341` is selected at runtime.
- Any successful original-client connection to a self-hosted server.

## Next trace
Disassemble the containing routines around `0x41bf644` and `0x41c0eb0`, identify their function boundaries and metadata/method-registration links, then trace the definitions of the registers forwarded as `x21/w19` and `x21/w20`. Keep the ServerList provenance claim open until an actual data-flow edge is demonstrated.

## Evidence
- GitHub Actions run 68: https://github.com/wan6sheng/688568/actions/runs/51942897247
- Artifact ID: `17909682887`
- Artifact: `zhuxian-native-transport-analysis`
