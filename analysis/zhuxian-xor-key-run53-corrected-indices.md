# Run 53 — corrected XorCrypto metadata indices

Date: 2026-12-26

This note supersedes the earlier assumption that indices `0xB757` and `0x5297` were the two key fields. The actual `XorCrypto` methods in the Run 53 disassembly show distinct metadata-usage indices:

- `XorCrypto._Xor` at RVA `0x552D898` checks and resolves usage index `0x2B2` (decimal 690) before taking the fallback path.
- `XorCrypto.XorEncrypt` at RVA `0x552D9B0` checks and resolves usage index `0x2B1` (decimal 689) before taking the fallback path.
- `XorCrypto` key initialization at RVA `0x552DA48` checks and resolves usage index `0xB756` (decimal 46934), not `0xB757`.
- The constructor at RVA `0x552DAE8` initializes the class object through global slot VA `0x8711A50`, then calls runtime class initialization at `0x763C5E0`.

The generic resolver helpers `0x53E9C24` and `0x53E9CD8` load the metadata-usage runtime class through global slot VA `0x870D118`, then follow object field `+0xB8`, dereference the table pointer, bounds-check the usage index at `+0x18`, and read the selected pointer at `+0x20 + index*8`.

The correct next extraction targets are therefore the runtime table entries for `0x2B1`, `0x2B2`, and `0xB756`, plus the static-field storage created by `0x763C5E0`. The prior script's reads at `0x8AEA448` and `0x8AB7E48` were based on an incorrect table base and must not be used.

No key bytes or key length are recovered by this note. The `_Xor` loop confirms the key is consumed as a repeating byte sequence and that the modulo divisor is obtained from a separate runtime value, but the exact source objects still need to be resolved.
