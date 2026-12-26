# Zhuxian 2.1198.0 XOR key — confirmed

Target APK SHA-256: `4a3c83b11023d94032991f22af15d3aa84768156d221c68a82864a3a29e83a8f`.

## Result

<badge>Confirmed</badge> The repeating XOR key used by the game-owned `XorCrypto` implementation is the 8-byte ASCII string:

```
#{37348}
```

Bytes (hex): `23 7B 33 37 33 34 38 7D`.

## Evidence chain

1. `XorCrypto` static constructor at RVA `0x552dae8` loads the string reference from global address `0x8711a50`.
2. The constructor obtains `Encoding.ASCII`, calls `GetBytes(string)`, stores the returned byte array in static field `s_Key`, and stores its length in `s_KeySize`.
3. The ARM64 dynamic relocation for global `0x8711a50` points to the string-literal reference table at `0x8a9a990`.
4. The first metadata pointer resolves to IL2CPP metadata offset `0x7197`; aligning to the containing 8-byte literal record gives entry `0x7190`.
5. The metadata header identifies the string-literal data section. The record at `0x7190` has length 8 and data index `0x910f`; the referenced bytes decode to ASCII `#{37348}`.

## Transform

The game XOR loop uses the key byte at `i % s_KeySize` for each payload byte. Message IDs 1–4 bypass this transform; other IDs use it. The 4-byte total-length and 2-byte message-ID header remains outside the XOR transform.

## Engineering consequence

The server can now encode/decode encrypted payloads for message IDs above 4 using the recovered key. This removes the previous crypto-key blocker for role creation, role selection and scene messages.

This does **not** by itself complete the private server: server-list redirection, login response semantics, role persistence, scene bootstrap and gameplay handlers still need implementation and original-client testing.
