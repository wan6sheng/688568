# Zhuxian endpoint capture object — round 67

## Workflow
Run [51942585410](https://github.com/wan6sheng/688568/actions/runs/51942585410) succeeded. Artifact ID: `17909289529`.

## New confirmed object-field writes

The round-67 disassembly of `0x46f99b0` shows the closure/capture object fields being populated before its cleanup/dispatch path:

- At `0x46f99d8`, incoming `x1` is preserved in `x23`; incoming `w2` is preserved in `w22`.
- At `0x46f9a60–0x46f9a74`, when the metadata branch takes the local construction path, `x23` is stored at original object offset `+0x20`, and `w22` is stored at original object offset `+0x28`.
- At `0x46f9a98–0x46f9aa0`, another capture is stored at `+0x48`.
- At `0x46f9b24–0x46f9b38`, the object pointer `x19` is passed to `0x46fa038`.
- The latter routine reads original-object `+0x20` and `+0x28` at `0x46fa0b4–0x46fa0b8`, then forwards them as address and port to `0x4c5a744`.

This closes the local object-construction link:
`0x46f99b0(x1, w2)` → closure object `[+0x20]=x1, [+0x28]=w2` → `0x46fa038` → endpoint writer `0x4c5a744` → `SocketAPI.Connect`.

## Remaining unknown source

The round-67 evidence identifies the immediate constructor parameters, but does not yet identify the caller-provided values passed as `x1/w2` into `0x46f99b0`. It therefore does not prove that these values came from the bundled server-list text, the reset list, a remote server-list response, or the localhost candidate `127.0.0.1:3341`.

## Next trace

Trace the caller of `0x46f99b0` (not merely the cleanup routine) and recover the values supplied in `x1` and `w2`. Prioritize existing app-code disassembly indexes and narrow callsite windows to avoid repeating a full-binary disassembly.
