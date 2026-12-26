# Run 58 correction: XOR key initializer is a metadata-resolved delegate call

Run 58 (workflow run 51917351107) completed successfully; artifact `17900316559`, SHA-256 `d77e9bd656edce64b1daa7d388883d3e69525feba2288f3e7d3cc5bf175fe3d0`.

The new disassembly corrects an earlier interpretation:

- `XorCrypto` method at RVA `0x552DA48` checks and resolves metadata usage index `0xB756`.
- The resolved pointer is passed as `x0` into `0x51C2AB0`, with the original arguments forwarded in `x1` and `w2`.
- `0x51C2AB0` is a generic managed delegate/invocation wrapper: it reads fields from the resolved object and invokes its target through the runtime dispatch path at `0x734803C`. It is **not** a direct static-field assignment routine.
- The separate method at `0x552D898` resolves index `0x2B2` as a guard/dispatch path for the XOR loop; `0x552D9B0` resolves `0x2B1` for its wrapper.
- The class static-constructor at `0x552DAE8` initializes runtime class state. Its global slots and static-field object remain separate from the metadata-resolved delegate pointer.

Therefore, `0xB756` must not be described as the key object or as a static-field write. It identifies a metadata usage entry that resolves to an invocation object. The key bytes and key length are still not recovered. The next analysis step is to trace the actual metadata usage table object reached by the resolver's global slot at VA `0x870D118`, and inspect the `0xB756` entry and adjacent runtime metadata pointers using the correct ELF mapping.

Confirmed XOR behavior remains: the loop reads a key-like managed string's length at `+0x18`, bytes at `+0x20`, selects `i % keyLength`, and XORs the selected byte with each packet payload byte.