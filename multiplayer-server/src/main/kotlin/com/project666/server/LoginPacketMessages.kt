package com.project666.server

data class CgLoginCredentials(
    val accountName: String?,
    val token: String?
)

/** Reads the two credential strings from CG_LOGIN; other fields are skipped. */
object CgLoginDecoder {
    fun decode(payload: ByteArray): CgLoginCredentials {
        val r = LoginProtoReader(payload)
        var accountName: String? = null
        var token: String? = null
        while (!r.done()) {
            val tag = r.varint().toInt()
            require(tag != 0) { "invalid CG_LOGIN protobuf tag" }
            when (tag ushr 3) {
                6 -> { r.wire(tag, 2); accountName = r.string() }
                7 -> { r.wire(tag, 2); token = r.string() }
                else -> r.skip(tag and 7)
            }
        }
        return CgLoginCredentials(accountName, token)
    }
}

/**
 * Minimal GC_LOGIN_RET for a local test account with no saved roles.
 * The client constructor initializes all repeated role lists as empty lists.
 */
data class GcLoginRetPayload(
    val result: Int = 0,
    val isInBigWorld: Boolean = false,
    val isConnectBigWorld: Boolean = false,
    val isInBattleWorld: Boolean = false,
    val isConnectBattleWorld: Boolean = false,
    val isInHallWorld: Boolean = false,
    val isInCrossWorld: Boolean = false
) {
    fun toPayload(): ByteArray = GameProtoWriter().also { w ->
        w.int32(1, result)                 // result
        w.bool(19, isInBigWorld)
        w.bool(20, isConnectBigWorld)
        w.bool(24, isInBattleWorld)
        w.bool(25, isConnectBattleWorld)
        w.bool(42, isInHallWorld)
        w.bool(53, isInCrossWorld)
    }.toByteArray()
}

private class LoginProtoReader(private val bytes: ByteArray) {
    private var p = 0
    fun done() = p == bytes.size
    fun varint(): Long {
        var value = 0L
        var shift = 0
        while (shift < 64) {
            require(p < bytes.size) { "truncated CG_LOGIN varint" }
            val b = bytes[p++].toInt() and 0xFF
            value = value or ((b and 0x7F).toLong() shl shift)
            if ((b and 0x80) == 0) return value
            shift += 7
        }
        throw IllegalArgumentException("CG_LOGIN varint too long")
    }
    fun string(): String {
        val n = varint()
        require(n >= 0 && n <= (bytes.size - p).toLong()) { "invalid CG_LOGIN string length" }
        val end = p + n.toInt()
        return bytes.copyOfRange(p, end).toString(Charsets.UTF_8).also { p = end }
    }
    fun wire(tag: Int, expected: Int) {
        require((tag and 7) == expected) { "unexpected CG_LOGIN wire type" }
    }
    fun skip(wire: Int) {
        when (wire) {
            0 -> varint()
            1 -> advance(8)
            2 -> {
                val n = varint()
                require(n >= 0 && n <= (bytes.size - p).toLong())
                advance(n.toInt())
            }
            5 -> advance(4)
            else -> throw IllegalArgumentException("unsupported CG_LOGIN wire type $wire")
        }
    }
    private fun advance(n: Int) {
        require(n >= 0 && n <= bytes.size - p) { "truncated CG_LOGIN field" }
        p += n
    }
}
