package com.project666.offlineserver.protocol

/**
 * XOR key recovered from the matching Zhuxian 2.1198.0 XorCrypto static
 * constructor and IL2CPP string-literal metadata.
 */
object GameProtocolCrypto {
    private val recoveredKey = byteArrayOf(
        0x23, 0x7B, 0x33, 0x37, 0x33, 0x34, 0x38, 0x7D
    )

    fun keyCopy(): ByteArray = recoveredKey.copyOf()
}
