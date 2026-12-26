package com.project666.server

data class XxRequestHeartbeatDecoded(
    val ansiTime: Int? = null,
    val ansiMillisecondsTime: Long? = null
)

object XxRequestHeartbeatDecoder {
    fun decode(payload: ByteArray): XxRequestHeartbeatDecoded {
        var offset = 0
        var ansiTime: Int? = null
        var ansiMilliseconds: Long? = null

        fun varint(): Long {
            var value = 0L
            var shift = 0
            while (shift < 64) {
                require(offset < payload.size) { "truncated heartbeat varint" }
                val b = payload[offset++].toInt() and 0xFF
                value = value or ((b and 0x7F).toLong() shl shift)
                if ((b and 0x80) == 0) return value
                shift += 7
            }
            throw IllegalArgumentException("heartbeat varint too long")
        }

        while (offset < payload.size) {
            val tag = varint().toInt()
            require(tag != 0) { "invalid heartbeat protobuf tag" }
            when (tag ushr 3) {
                1 -> {
                    require((tag and 7) == 0) { "invalid ansi_time wire type" }
                    ansiTime = varint().toInt()
                }
                2 -> {
                    require((tag and 7) == 0) { "invalid ansi_milesec_time wire type" }
                    ansiMilliseconds = varint()
                }
                else -> when (tag and 7) {
                    0 -> varint()
                    1 -> { require(payload.size - offset >= 8); offset += 8 }
                    2 -> {
                        val length = varint()
                        require(length >= 0 && length <= (payload.size - offset).toLong())
                        offset += length.toInt()
                    }
                    5 -> { require(payload.size - offset >= 4); offset += 4 }
                    else -> throw IllegalArgumentException("unsupported heartbeat wire type")
                }
            }
        }
        return XxRequestHeartbeatDecoded(ansiTime, ansiMilliseconds)
    }
}
