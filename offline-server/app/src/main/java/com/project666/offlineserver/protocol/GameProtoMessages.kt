package com.project666.offlineserver.protocol

import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets

/**
 * Protobuf payload schemas recovered from the matching Zhuxian 2.1198.0
 * IL2CPP serializer/deserializer. These builders encode payloads only; the
 * six-byte game TCP frame is added by GamePacketCodec.
 */
internal class GameProtoWriter {
    private val out = ByteArrayOutputStream()

    fun int32(field: Int, value: Int) {
        tag(field, 0)
        // protobuf int32 sign-extends negative values to a 10-byte varint.
        varint(value.toLong())
    }

    fun uint64(field: Int, value: Long) {
        tag(field, 0)
        varint(value)
    }

    fun bool(field: Int, value: Boolean) {
        tag(field, 0)
        varint(if (value) 1L else 0L)
    }

    fun string(field: Int, value: String) {
        bytes(field, value.toByteArray(StandardCharsets.UTF_8))
    }

    fun bytes(field: Int, value: ByteArray) {
        tag(field, 2)
        varint(value.size.toLong())
        out.write(value)
    }

    fun toByteArray(): ByteArray = out.toByteArray()

    private fun tag(field: Int, wireType: Int) {
        require(field > 0) { "protobuf field number must be positive" }
        varint(((field shl 3) or wireType).toLong())
    }

    private fun varint(input: Long) {
        var value = input
        while ((value and -128L) != 0L) {
            out.write(((value.toInt() and 0x7F) or 0x80))
            value = value ushr 7
        }
        out.write(value.toInt() and 0x7F)
    }
}

/**
 * CG_LOGIN message ID 1. Nullable properties preserve the client's
 * has_field semantics: null omits a field, while false/0 are encoded.
 */
data class CgLogin(
    val loginType: Int? = null,                 // field 1, varint
    val gameVersion: Int? = null,               // field 2, varint
    val programVersion: Int? = null,            // field 3, varint
    val forceEnter: Boolean? = null,            // field 4, varint
    val maxPacketId: Int? = null,               // field 5, varint
    val accountName: String? = null,            // field 6, length-delimited
    val token: String? = null,                  // field 7, length-delimited
    val bios: Int? = null,                      // field 8, varint
    val biMac: String? = null,                  // field 9, length-delimited
    val rapidValidateCode: Int? = null,         // field 10, varint
    val autoSelectRoleGuid: Long? = null,       // field 11, varint
    val onePushId: String? = null,              // field 12, length-delimited
    val accountActivation: String? = null,      // field 13, length-delimited
    val mediaId: Int? = null,                   // field 14, varint
    val phoneModel: String? = null,             // field 15, length-delimited
    val mumu: Boolean? = null,                  // field 16, varint
    val deviceType: Int? = null                 // field 17, varint
) {
    fun toPayload(): ByteArray = GameProtoWriter().also { w ->
        loginType?.let { w.int32(1, it) }
        gameVersion?.let { w.int32(2, it) }
        programVersion?.let { w.int32(3, it) }
        forceEnter?.let { w.bool(4, it) }
        maxPacketId?.let { w.int32(5, it) }
        accountName?.let { w.string(6, it) }
        token?.let { w.string(7, it) }
        bios?.let { w.int32(8, it) }
        biMac?.let { w.string(9, it) }
        rapidValidateCode?.let { w.int32(10, it) }
        autoSelectRoleGuid?.let { w.uint64(11, it) }
        onePushId?.let { w.string(12, it) }
        accountActivation?.let { w.string(13, it) }
        mediaId?.let { w.int32(14, it) }
        phoneModel?.let { w.string(15, it) }
        mumu?.let { w.bool(16, it) }
        deviceType?.let { w.int32(17, it) }
    }.toByteArray()
}

/** XX_REQUEST_HEARTBEAT, message ID 3. */
data class XxRequestHeartbeat(
    val ansiTime: Int? = null,                  // field 1, varint
    val ansiMillisecondsTime: Long? = null      // field 2, varint
) {
    fun toPayload(): ByteArray = GameProtoWriter().also { w ->
        ansiTime?.let { w.int32(1, it) }
        ansiMillisecondsTime?.let { w.uint64(2, it) }
    }.toByteArray()
}

/** XX_RESPONSE_HEARTBEAT, message ID 4. */
data class XxResponseHeartbeat(
    val ansiMillisecondsTime: Long? = null,     // field 1, varint
    val tickMillisecondsTime: Long? = null      // field 2, varint
) {
    fun toPayload(): ByteArray = GameProtoWriter().also { w ->
        ansiMillisecondsTime?.let { w.uint64(1, it) }
        tickMillisecondsTime?.let { w.uint64(2, it) }
    }.toByteArray()
}
