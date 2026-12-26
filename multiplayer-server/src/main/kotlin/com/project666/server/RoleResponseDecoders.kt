package com.project666.server

data class GcSelectRoleRet(
    val result: Int? = null,
    val playerGuid: Long? = null,
    val freezeMinute: Int? = null,
    val freezeReason: Int? = null,
    val startFreeze: Long? = null
) {
    fun toPayload(): ByteArray = GameProtoWriter().also { w ->
        result?.let { w.int32(1, it) }
        playerGuid?.let { w.uint64(2, it) }
        freezeMinute?.let { w.int32(3, it) }
        freezeReason?.let { w.int32(4, it) }
        startFreeze?.let { w.uint64(5, it) }
    }.toByteArray()
}

data class GcCreateRoleRet(
    val createResult: Int? = null,
    val name: String? = null,
    val sex: Int? = null,
    val profession: Int? = null,
    val guid: Long? = null,
    val hairVisual: Int? = null,
    val faceVisual: Int? = null,
    val bodyVisual: Int? = null,
    val createRoleTime: Long? = null
) {
    fun toPayload(): ByteArray = GameProtoWriter().also { w ->
        createResult?.let { w.int32(1, it) }
        name?.let { w.string(2, it) }
        sex?.let { w.int32(3, it) }
        profession?.let { w.int32(4, it) }
        guid?.let { w.uint64(5, it) }
        hairVisual?.let { w.int32(6, it) }
        faceVisual?.let { w.int32(7, it) }
        bodyVisual?.let { w.int32(8, it) }
        createRoleTime?.let { w.uint64(9, it) }
    }.toByteArray()
}

object RoleResponseDecoders {
    fun decodeSelect(payload: ByteArray): GcSelectRoleRet {
        val r = Reader(payload)
        var result: Int? = null
        var guid: Long? = null
        var freezeMinute: Int? = null
        var freezeReason: Int? = null
        var startFreeze: Long? = null
        while (!r.done()) {
            val tag = r.varint().toInt()
            require(tag != 0)
            when (tag ushr 3) {
                1 -> { r.wire(tag, 0); result = r.varint().toInt() }
                2 -> { r.wire(tag, 0); guid = r.varint() }
                3 -> { r.wire(tag, 0); freezeMinute = r.varint().toInt() }
                4 -> { r.wire(tag, 0); freezeReason = r.varint().toInt() }
                5 -> { r.wire(tag, 0); startFreeze = r.varint() }
                else -> r.skip(tag and 7)
            }
        }
        return GcSelectRoleRet(result, guid, freezeMinute, freezeReason, startFreeze)
    }

    fun decodeCreate(payload: ByteArray): GcCreateRoleRet {
        val r = Reader(payload)
        var result: Int? = null
        var name: String? = null
        var sex: Int? = null
        var profession: Int? = null
        var guid: Long? = null
        var hair: Int? = null
        var face: Int? = null
        var body: Int? = null
        var created: Long? = null
        while (!r.done()) {
            val tag = r.varint().toInt()
            require(tag != 0)
            when (tag ushr 3) {
                1 -> { r.wire(tag, 0); result = r.varint().toInt() }
                2 -> { r.wire(tag, 2); name = r.string() }
                3 -> { r.wire(tag, 0); sex = r.varint().toInt() }
                4 -> { r.wire(tag, 0); profession = r.varint().toInt() }
                5 -> { r.wire(tag, 0); guid = r.varint() }
                6 -> { r.wire(tag, 0); hair = r.varint().toInt() }
                7 -> { r.wire(tag, 0); face = r.varint().toInt() }
                8 -> { r.wire(tag, 0); body = r.varint().toInt() }
                9 -> { r.wire(tag, 0); created = r.varint() }
                else -> r.skip(tag and 7)
            }
        }
        return GcCreateRoleRet(result, name, sex, profession, guid, hair, face, body, created)
    }

    private class Reader(private val bytes: ByteArray) {
        private var p = 0
        fun done() = p == bytes.size
        fun varint(): Long {
            var out = 0L
            var shift = 0
            while (shift < 64) {
                require(p < bytes.size) { "truncated role response varint" }
                val b = bytes[p++].toInt() and 0xFF
                out = out or ((b and 0x7F).toLong() shl shift)
                if ((b and 0x80) == 0) return out
                shift += 7
            }
            throw IllegalArgumentException("role response varint too long")
        }
        fun string(): String {
            val n = varint()
            require(n >= 0 && n <= (bytes.size - p).toLong()) { "invalid role response string length" }
            val end = p + n.toInt()
            return bytes.copyOfRange(p, end).toString(Charsets.UTF_8).also { p = end }
        }
        fun wire(tag: Int, expected: Int) {
            require((tag and 7) == expected) { "unexpected role response wire type" }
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
                else -> throw IllegalArgumentException("unsupported role response wire type $wire")
            }
        }
        private fun advance(n: Int) {
            require(n >= 0 && n <= bytes.size - p) { "truncated role response field" }
            p += n
        }
    }
}
