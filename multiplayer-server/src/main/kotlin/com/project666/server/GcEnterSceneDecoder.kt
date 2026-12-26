package com.project666.server

data class GcEnterScene(
    val sceneClass: Int? = null,
    val sceneInstance: Int? = null,
    val sceneInstanceCount: Int? = null,
    val sceneActivation: List<Int> = emptyList(),
    val mainPlayerServerId: Int? = null,
    val posX: Float? = null,
    val posZ: Float? = null,
    val posY: Float? = null,
    val createRoleTime: Long? = null,
    val shenwuTier: Int? = null,
    val serverVersion: String? = null,
    val serverCompilerDateTime: String? = null,
    val worldBossLevel: Int? = null
)

/** Partial GC_ENTER_SCENE decoder for the 13 recovered fields. */
object GcEnterSceneDecoder {
    fun decode(payload: ByteArray): GcEnterScene {
        val r = Reader(payload)
        var sceneClass: Int? = null
        var sceneInstance: Int? = null
        var sceneCount: Int? = null
        val activation = mutableListOf<Int>()
        var serverId: Int? = null
        var x: Float? = null
        var z: Float? = null
        var y: Float? = null
        var created: Long? = null
        var tier: Int? = null
        var version: String? = null
        var compilerTime: String? = null
        var bossLevel: Int? = null

        while (!r.done()) {
            val tag = r.varint().toInt()
            require(tag != 0) { "invalid scene protobuf tag" }
            when (tag ushr 3) {
                1 -> { r.wire(tag, 0); sceneClass = r.varint().toInt() }
                2 -> { r.wire(tag, 0); sceneInstance = r.varint().toInt() }
                3 -> { r.wire(tag, 0); sceneCount = r.varint().toInt() }
                4 -> r.repeatedInt(tag, activation)
                5 -> { r.wire(tag, 0); serverId = r.varint().toInt() }
                6 -> { r.wire(tag, 5); x = r.float32() }
                7 -> { r.wire(tag, 5); z = r.float32() }
                8 -> { r.wire(tag, 5); y = r.float32() }
                9 -> { r.wire(tag, 0); created = r.varint() }
                10 -> { r.wire(tag, 0); tier = r.varint().toInt() }
                11 -> { r.wire(tag, 2); version = r.string() }
                12 -> { r.wire(tag, 2); compilerTime = r.string() }
                13 -> { r.wire(tag, 0); bossLevel = r.varint().toInt() }
                else -> r.skip(tag and 7)
            }
        }
        return GcEnterScene(sceneClass, sceneInstance, sceneCount, activation, serverId, x, z, y, created, tier, version, compilerTime, bossLevel)
    }

    private class Reader(private val bytes: ByteArray) {
        private var p = 0
        fun done() = p == bytes.size
        fun varint(): Long {
            var value = 0L
            var shift = 0
            while (shift < 64) {
                require(p < bytes.size) { "truncated scene varint" }
                val b = bytes[p++].toInt() and 0xFF
                value = value or ((b and 0x7F).toLong() shl shift)
                if ((b and 0x80) == 0) return value
                shift += 7
            }
            throw IllegalArgumentException("scene varint too long")
        }
        fun string(): String {
            val n = varint()
            require(n >= 0 && n <= (bytes.size - p).toLong())
            val end = p + n.toInt()
            return bytes.copyOfRange(p, end).toString(Charsets.UTF_8).also { p = end }
        }
        fun float32(): Float {
            require(bytes.size - p >= 4) { "truncated scene fixed32" }
            val bits = (bytes[p].toInt() and 0xFF) or
                ((bytes[p + 1].toInt() and 0xFF) shl 8) or
                ((bytes[p + 2].toInt() and 0xFF) shl 16) or
                ((bytes[p + 3].toInt() and 0xFF) shl 24)
            p += 4
            return Float.fromBits(bits)
        }
        fun wire(tag: Int, expected: Int) {
            require((tag and 7) == expected) { "unexpected scene wire type" }
        }
        fun repeatedInt(tag: Int, target: MutableList<Int>) {
            when (tag and 7) {
                0 -> target += varint().toInt()
                2 -> {
                    val n = varint()
                    require(n >= 0 && n <= (bytes.size - p).toLong())
                    val end = p + n.toInt()
                    while (p < end) target += varint().toInt()
                    require(p == end)
                }
                else -> throw IllegalArgumentException("unsupported scene activation wire type")
            }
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
                else -> throw IllegalArgumentException("unsupported scene wire type $wire")
            }
        }
        private fun advance(n: Int) {
            require(n >= 0 && n <= bytes.size - p) { "truncated scene field" }
            p += n
        }
    }
}
