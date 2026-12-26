# Run 56 XOR object mapping findings

Run 56 (workflow run 51917136095) completed successfully. Artifact: 17900485235, SHA-256 bf00b0f2d5eb44cbe522d1e2e7f760c6ec1f210d272a092cff37fa2c2cd54500.

Verified ELF layout from the artifact's program headers:
- The RW LOAD segment at VA 0x877cf38 maps to file offset 0x8770f38, so file offset = VA - 0xC000 for the relevant addresses.
- The relocation at VA 0x86ebd28 resolves to VA 0x8a06908. The corrected file dump is therefore at 0x89fa908.
- The corrected class-area dump contains repeated 64-bit values in the 0x2001a8xx range. These are not yet established as the runtime XOR key or key bytes; do not treat them as plaintext.
- The class-area +0xB8 bytes likewise do not reveal the runtime-initialized pointer directly in the on-disk image.
- The actual XOR loop at RVA 0x552d898 reads a managed string-like object at offset +0x20, its length at +0x18, and uses the static field data reached through the XorCrypto class object's +0xB8 slot. It computes i modulo the configured key length and XORs each payload byte with the selected key byte.
- The key-init wrapper at RVA 0x552da48 resolves metadata usage index 0xB756 and passes the resolved object to the generic static-field assignment trampoline at 0x51c2ab0. The encrypt wrapper resolves index 0x2B1; the XOR loop's metadata guard resolves index 0x2B2.
- The class constructor separately resolves 0xB757 and 0x5297 into static fields +0x30 and +0x38 of a helper object. Those are not proven to be the XOR key.

Conclusion: transport XOR algorithm and key-object access path are confirmed, but actual key bytes and length remain unconfirmed. Run 57 will inspect the generic static-field assignment path and metadata-usage resolver around the exact key-init call to determine whether the object can be statically recovered.