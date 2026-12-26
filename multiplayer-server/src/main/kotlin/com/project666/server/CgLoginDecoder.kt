package com.project666.server

/** Parsed fields from the client's message-ID 1 CG_LOGIN packet. Never log token values. */
data class CgLogin(
    val loginType: Int? = null,
    val gameVersion: Int? = null,
    val programVersion: Int? = null,
    val forceEnter: Boolean? = null,
    val maxPacketId: Int? = null,
    val accountName: String? = null,
    val token: String? = null,
    val bios: Int? = null,
    val biMac: String? = null,
    val rapidValidateCode: Int? = null,
    val autoSelectRoleGuid: Long? = null,
    val onePushId: String? = null,
    val accountActivation: String? = null,
    val mediaId: Int? = null,
    val phoneModel: String? = null,
    val mumu: Boolean? = null,
    val deviceType: Int? = null
)

/** Decoder for the 17 fields confirmed in CG_LOGIN.Serialize in the target client. */
object CgLoginDecoder {
    fun decode(payload: ByteArray): CgLogin {
        val r = LoginProtoReader(payload)
        var loginType: Int? = null; var gameVersion: Int? = null; var programVersion: Int? = null
        var forceEnter: Boolean? = null; var maxPacketId: Int? = null
        var accountName: String? = null; var token: String? = null; var bios: Int? = null
        var biMac: String? = null; var rapid: Int? = null; var roleGuid: Long? = null
        var pushId: String? = null; var activation: String? = null; var mediaId: Int? = null
        var phone: String? = null; var mumu: Boolean? = null; var deviceType: Int? = null
        while (!r.done()) {
            val tag = r.varint().toInt()
            require(tag != 0) { "invalid protobuf tag" }
            when (tag ushr 3) {
                1 -> { r.expect(tag, 0); loginType = r.varint().toInt() }
                2 -> { r.expect(tag, 0); gameVersion = r.varint().toInt() }
                3 -> { r.expect(tag, 0); programVersion = r.varint().toInt() }
                4 -> { r.expect(tag, 0); forceEnter = r.varint() != 0L }
                5 -> { r.expect(tag, 0); maxPacketId = r.varint().toInt() }
                6 -> { r.expect(tag, 2); accountName = r.string() }
                7 -> { r.expect(tag, 2); token = r.string() }
                8 -> { r.expect(tag, 0); bios = r.varint().toInt() }
                9 -> { r.expect(tag, 2); biMac = r.string() }
                10 -> { r.expect(tag, 0); rapid = r.varint().toInt() }
                11 -> { r.expect(tag, 0); roleGuid = r.varint() }
                12 -> { r.expect(tag, 2); pushId = r.string() }
                13 -> { r.expect(tag, 2); activation = r.string() }
                14 -> { r.expect(tag, 0); mediaId = r.varint().toInt() }
                15 -> { r.expect(tag, 2); phone = r.string() }
                16 -> { r.expect(tag, 0); mumu = r.varint() != 0L }
                17 -> { r.expect(tag, 0); deviceType = r.varint().toInt() }
                else -> r.skip(tag and 7)
            }
        }
        return CgLogin(loginType, gameVersion, programVersion, forceEnter, maxPacketId,
            accountName, token, bios, biMac, rapid, roleGuid, pushId, activation, mediaId,
            phone, mumu, deviceType)
    }
}

private class LoginProtoReader(private val data: ByteArray) {
    private var offset = 0
    fun done() = offset == data.size
    fun varint(): Long {
        var value = 0L
        var shift = 0
        while (shift < 64) {
            require(offset < data.size) { "truncated protobuf varint" }
            val b = data[offset++].toInt() and 0xff
            value = value or ((b and 0x7f).toLong() shl shift)
            if ((b and 0x80) == 0) return value
            shift += 7
        }
        throw IllegalArgumentException("protobuf varint too long")
    }
    fun string(): String {
        val length = varint()
        require(length >= 0 && length <= (data.size - offset).toLong()) { "invalid protobuf string length" }
        val end = offset + length.toInt()
        return data.copyOfRange(offset, end).toString(Charsets.UTF_8).also { offset = end }
    }
    fun expect(tag: Int, wire: Int) {
        require((tag and 7) == wire) { "unexpected wire type for field ${tag ushr 3}" }
    }
    fun skip(wire: Int) {
        when (wire) {
            0 -> varint()
            1 -> advance(8)
            2 -> {
                val length = varint()
                require(length >= 0 && length <= (data.size - offset).toLong()) { "invalid unknown field length" }
                advance(length.toInt())
            }
            5 -> advance(4)
            else -> throw IllegalArgumentException("unsupported protobuf wire type $wire")
        }
    }
    private fun advance(count: Int) {
        require(count >= 0 && count <= data.size - offset) { "truncated protobuf field" }
        offset += count
    }
}
