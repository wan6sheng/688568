# Run 53 follow-up — correct metadata-usage object path

Date: 2026-12-26

## New confirmed detail
The disassembly of `0x53E9C24` and `0x53E9CD8` makes the runtime layout explicit. The resolver does **not** index a raw global-metadata table directly. It:
1. Loads a runtime metadata/class object through the global slot at VA `0x870D118`.
2. Dereferences the object's field at offset `0xB8`, then the pointer stored there.
3. Reads the usage-count at offset `0x18`.
4. Computes the selected entry as `base + usageIndex * 8 + 0x20`.
5. Reads the resolved object pointer from that entry.

The relocation table maps VA `0x870D118` to VA `0x89FB878`. The same helper uses a second class/global slot at VA `0x872BA18`, relocated to VA `0x89F5F98`.

## Correction to the Run 53 parser
The parser's assumed base `0x8A8E990` was not the runtime usage-entry array. It was the relocation target at VA `0x8A9A990` of a different XorCrypto global slot. Reading `base + index * 8` therefore produced unrelated bytes. The out-of-range candidate indices were artifacts of that incorrect base assumption, not evidence that the two usages are invalid.

The static constructor call sites remain confirmed: `XorCrypto..cctor` calls the resolver with `0xB757` and `0x5297`. The next pass must dump and follow the object chain from `0x870D118 -> 0x89FB878 -> field +0xB8 -> usage table object -> field +0x20 + index*8`, and the parallel chain through `0x872BA18 -> 0x89F5F98`.

## Status
No XOR key value is claimed yet. The key string and key length must be traced from the resolved pointers into the static fields and checked against the XOR loop, which reads key bytes from the static key object and uses the static key size for modulo indexing.
