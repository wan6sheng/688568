package com.project666.offlineserver.protocol

/** CG_CREATE_ROLE, message ID 23. Nullable values preserve has_field semantics. */
data class CgCreateRole(
    val name: String? = null,                    // field 1, string
    val sex: Int? = null,                        // field 2, int32
    val profession: Int? = null,                 // field 3, int32
    val defaultHairVisual: Int? = null,          // field 4, int32
    val defaultFaceVisual: Int? = null,          // field 5, int32
    val defaultBodyVisual: Int? = null,          // field 6, int32
    val activationCode: String? = null,          // field 7, string
    val storyMode: Int? = null,                  // field 8, int32
    val agentAdParamId: String? = null,          // field 9, string
    val agentAdParamChannel: String? = null,     // field 10, string
    val packageName: String? = null,             // field 11, string
    val ornamentVisible: Boolean? = null        // field 12, bool
) {
    fun toPayload(): ByteArray = GameProtoWriter().also { w ->
        name?.let { w.string(1, it) }
        sex?.let { w.int32(2, it) }
        profession?.let { w.int32(3, it) }
        defaultHairVisual?.let { w.int32(4, it) }
        defaultFaceVisual?.let { w.int32(5, it) }
        defaultBodyVisual?.let { w.int32(6, it) }
        activationCode?.let { w.string(7, it) }
        storyMode?.let { w.int32(8, it) }
        agentAdParamId?.let { w.string(9, it) }
        agentAdParamChannel?.let { w.string(10, it) }
        packageName?.let { w.string(11, it) }
        ornamentVisible?.let { w.bool(12, it) }
    }.toByteArray()
}

/** CG_SELECT_ROLE, message ID 24. */
data class CgSelectRole(
    val roleGuid: Long? = null,                  // field 1, uint64
    val agentAdParamId: String? = null,           // field 2, string
    val agentAdParamChannel: String? = null,      // field 3, string
    val packageName: String? = null               // field 4, string
) {
    fun toPayload(): ByteArray = GameProtoWriter().also { w ->
        roleGuid?.let { w.uint64(1, it) }
        agentAdParamId?.let { w.string(2, it) }
        agentAdParamChannel?.let { w.string(3, it) }
        packageName?.let { w.string(4, it) }
    }.toByteArray()
}

object CgCreateRoleDecoder {
    fun decode(payload: ByteArray): CgCreateRole {
        val r = GameProtoReader(payload)
        var name: String? = null; var sex: Int? = null; var profession: Int? = null
        var hair: Int? = null; var face: Int? = null; var body: Int? = null
        var activation: String? = null; var story: Int? = null
        var adId: String? = null; var adChannel: String? = null
        var packageName: String? = null; var ornament: Boolean? = null
        while (!r.done()) {
            val tag = r.varint().toInt()
            require(tag != 0) { "invalid protobuf tag" }
            when (tag ushr 3) {
                1 -> { r.expect(tag, 2); name = r.string() }
                2 -> { r.expect(tag, 0); sex = r.varint().toInt() }
                3 -> { r.expect(tag, 0); profession = r.varint().toInt() }
                4 -> { r.expect(tag, 0); hair = r.varint().toInt() }
                5 -> { r.expect(tag, 0); face = r.varint().toInt() }
                6 -> { r.expect(tag, 0); body = r.varint().toInt() }
                7 -> { r.expect(tag, 2); activation = r.string() }
                8 -> { r.expect(tag, 0); story = r.varint().toInt() }
                9 -> { r.expect(tag, 2); adId = r.string() }
                10 -> { r.expect(tag, 2); adChannel = r.string() }
                11 -> { r.expect(tag, 2); packageName = r.string() }
                12 -> { r.expect(tag, 0); ornament = r.varint() != 0L }
                else -> r.skip(tag and 7)
            }
        }
        return CgCreateRole(name, sex, profession, hair, face, body, activation, story,
            adId, adChannel, packageName, ornament)
    }
}

object CgSelectRoleDecoder {
    fun decode(payload: ByteArray): CgSelectRole {
        val r = GameProtoReader(payload)
        var guid: Long? = null; var adId: String? = null
        var adChannel: String? = null; var packageName: String? = null
        while (!r.done()) {
            val tag = r.varint().toInt()
            require(tag != 0) { "invalid protobuf tag" }
            when (tag ushr 3) {
                1 -> { r.expect(tag, 0); guid = r.varint() }
                2 -> { r.expect(tag, 2); adId = r.string() }
                3 -> { r.expect(tag, 2); adChannel = r.string() }
                4 -> { r.expect(tag, 2); packageName = r.string() }
                else -> r.skip(tag and 7)
            }
        }
        return CgSelectRole(guid, adId, adChannel, packageName)
    }
}
