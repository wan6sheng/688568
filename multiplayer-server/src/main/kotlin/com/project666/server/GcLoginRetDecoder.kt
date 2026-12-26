package com.project666.server

/**
 * Partial GC_LOGIN_RET decoder recovered from the first 15 tags in the client
 * deserializer. Later world/appearance fields are skipped as unknown fields.
 */
data class GcLoginRet(
    val result: Int? = null,
    val validateProcessFailCode: Int? = null,
    val validateFailCode: Int? = null,
    val validateFailMessage: String? = null,
    val rapidValidateCode: Int? = null,
    val roleGuids: List<Long> = emptyList(),
    val roleNames: List<String> = emptyList(),
    val roleProfessions: List<Int> = emptyList(),
    val roleLevels: List<Int> = emptyList(),
    val roleSexes: List<Int> = emptyList(),
    val roleHairVisuals: List<Int> = emptyList(),
    val roleFaceVisuals: List<Int> = emptyList(),
    val roleWeaponVisuals: List<Int> = emptyList(),
    val roleTalismanVisuals: List<Int> = emptyList(),
    val roleBodyVisuals: List<Int> = emptyList()
)

object GcLoginRetDecoder {
    fun decode(payload: ByteArray): GcLoginRet {
        val c = Cursor(payload)
        var result: Int? = null
        var processFail: Int? = null
        var failCode: Int? = null
        var failMessage: String? = null
        var rapidCode: Int? = null
        val guids = mutableListOf<Long>()
        val names = mutableListOf<String>()
        val professions = mutableListOf<Int>()
        val levels = mutableListOf<Int>()
        val sexes = mutableListOf<Int>()
        val hair = mutableListOf<Int>()
        val face = mutableListOf<Int>()
        val weapon = mutableListOf<Int>()
        val talisman = mutableListOf<Int>()
        val body = mutableListOf<Int>()

        while (!c.exhausted()) {
            val tag = c.readVarint().toInt()
            require(tag != 0) { "invalid protobuf tag 0" }
            val field = tag ushr 3
            val wire = tag and 7
            when (field) {
                1 -> { c.requireWire(wire, 0); result = c.readVarint().toInt() }
                2 -> { c.requireWire(wire, 0); processFail = c.readVarint().toInt() }
                3 -> { c.requireWire(wire, 0); failCode = c.readVarint().toInt() }
                4 -> { c.requireWire(wire, 2); failMessage = c.readString() }
                5 -> { c.requireWire(wire, 0); rapidCode = c.readVarint().toInt() }
                6 -> c.readRepeatedLong(wire, guids)
                7 -> { c.requireWire(wire, 2); names += c.readString() }
                8 -> c.readRepeatedInt(wire, professions)
                9 -> c.readRepeatedInt(wire, levels)
                10 -> c.readRepeatedInt(wire, sexes)
                11 -> c.readRepeatedInt(wire, hair)
                12 -> c.readRepeatedInt(wire, face)
                13 -> c.readRepeatedInt(wire, weapon)
                14 -> c.readRepeatedInt(wire, talisman)
                15 -> c.readRepeatedInt(wire, body)
                else -> c.skip(wire)
            }
        }
        return GcLoginRet(
            result, processFail, failCode, failMessage, rapidCode,
            guids, names, professions, levels, sexes, hair, face, weapon, talisman, body
        )
    }

    private class Cursor(private val data: ByteArray) {
        private var pos = 0
        fun exhausted() = pos == data.size

        fun readVarint(): Long {
            var value = 0L
            var shift = 0
            while (shift < 64) {
                require(pos < data.size) { "truncated protobuf varint" }
                val b = data[pos++].toInt() and 0xFF
                value = value or ((b and 0x7F).toLong() shl shift)
                if ((b and 0x80) == 0) return value
                shift += 7
            }
            throw IllegalArgumentException("protobuf varint is too long")
        }

        fun readString(): String {
            val bytes = readBytes()
            return bytes.toString(Charsets.UTF_8)
        }

        private fun readBytes(): ByteArray {
            val length = readVarint()
            require(length >= 0 && length <= (data.size - pos).toLong()) { "invalid protobuf length" }
            val end = pos + length.toInt()
            return data.copyOfRange(pos, end).also { pos = end }
        }

        fun readRepeatedLong(wire: Int, target: MutableList<Long>) {
            when (wire) {
                0 -> target += readVarint()
                2 -> {
                    val packed = Cursor(readBytes())
                    while (!packed.exhausted()) target += packed.readVarint()
                }
                else -> throw IllegalArgumentException("unsupported repeated numeric wire type $wire")
            }
        }

        fun readRepeatedInt(wire: Int, target: MutableList<Int>) {
            when (wire) {
                0 -> target += readVarint().toInt()
                2 -> {
                    val packed = Cursor(readBytes())
                    while (!packed.exhausted()) target += packed.readVarint().toInt()
                }
                else -> throw IllegalArgumentException("unsupported repeated numeric wire type $wire")
            }
        }

        fun requireWire(actual: Int, expected: Int) {
            require(actual == expected) { "unexpected protobuf wire type $actual (expected $expected)" }
        }

        fun skip(wire: Int) {
            when (wire) {
                0 -> readVarint()
                1 -> advance(8)
                2 -> {
                    val n = readVarint()
                    require(n >= 0 && n <= (data.size - pos).toLong()) { "invalid unknown-field length" }
                    advance(n.toInt())
                }
                5 -> advance(4)
                else -> throw IllegalArgumentException("unsupported protobuf wire type $wire")
            }
        }

        private fun advance(count: Int) {
            require(count >= 0 && count <= data.size - pos) { "truncated protobuf field" }
            pos += count
        }
    }
}
