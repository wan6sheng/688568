# Run 55 result and offset correction

Run 55 (`51916924454`) completed successfully and uploaded artifact `17898949531` (`zhuxian-native-transport-analysis`). It confirms the following from the disassembly:

- `_Xor` reads the class pointer from global slot VA `0x86ebd28`.
- ELF `R_AARCH64_RELATIVE` relocates that slot to VA `0x8a06908`.
- The XOR loop reads the class object's `+0xB8` field and follows the resulting pointer to obtain the key object and key length.
- Metadata usage index `0x2B2` is resolved for the XOR operation; `0x2B1` is used by the encrypt wrapper; `0xB756` is used by the separate key-init method.

Important correction: the first Run 55 dump command used an incorrect VA-to-file-offset conversion for the new class-object bytes. The artifact's `XorCrypto.actual-class-object.hex` and `XorCrypto.actual-class-plus-b8.hex` therefore do not represent VA `0x8a06908` and its `+0xB8` field. The relevant RW PT_LOAD segment maps `VA 0x877cf38` to file offset `0x8770f38`, so the correct mapping is `file_offset = VA - 0x6c000` for these addresses. Correct file offsets are:

- class object VA `0x8a06908` -> file `0x89fa908`
- class `+0xB8` VA `0x8a069c0` -> file `0x89fa9c0`
- global slot VA `0x86ebd28` -> file `0x86dfd28`

Workflow correction committed as `f13be2b1af5896171ad0a6ac9dad8e1bdc20ee17`. Do not infer key bytes from the incorrectly mapped Run 55 dumps. Key bytes and length remain unresolved until the corrected extraction completes.
