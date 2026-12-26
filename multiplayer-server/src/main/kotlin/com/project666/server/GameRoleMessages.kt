package com.project666.server

/** CG_CREATE_ROLE (message ID 23), fields recovered from the target serializer. */
data class CgCreateRole(
    val name: String? = null,                 // field 1
    val sex: Int? = null,                     // field 2
    val profession: Int? = null,              // field 3
    val defaultHairVisual: Int? = null,       // field 4
    val defaultFaceVisual: Int? = null,       // field 5
    val defaultBodyVisual: Int? = null,       // field 6
    val activationCode: String? = null,       // field 7
    val storyMode: Int? = null,               // field 8
    val agentAdParamId: String? = null,       // field 9
    val agentAdParamChannel: String? = null,  // field 10
    val packageName: String? = null,          // field 11
    val ornamentVisible: Boolean? = null      // field 12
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

/** CG_SELECT_ROLE (message ID 24). */
data class CgSelectRole(
    val roleGuid: Long? = null,              // field 1
    val agentAdParamId: String? = null,       // field 2
    val agentAdParamChannel: String? = null,  // field 3
    val packageName: String? = null          // field 4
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

/** GC_CREATE_ROLE_RET (message ID 26); field layout from target class/deserializer. */
data class GcCreateRoleRet(
    val createResult: Int? = null,            // field 1
    val name: String? = null,                 // field 2
    val sex: Int? = null,                     // field 3
    val profession: Int? = null,              // field 4
    val guid: Long? = null,                   // field 5
    val hairVisual: Int? = null,              // field 6
    val faceVisual: Int? = null,              // field 7
    val bodyVisual: Int? = null,              // field 8
    val createRoleTime: Long? = null          // field 9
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

/** GC_SELECT_ROLE_RET (message ID 25); field layout from target deserializer. */
data class GcSelectRoleRet(
    val result: Int? = null,                  // field 1
    val playerGuid: Long? = null,             // field 2
    val freezeMinute: Int? = null,             // field 3
    val freezeReason: Int? = null,             // field 4
    val startFreeze: Long? = null              // field 5
) {
    fun toPayload(): ByteArray = GameProtoWriter().also { w ->
        result?.let { w.int32(1, it) }
        playerGuid?.let { w.uint64(2, it) }
        freezeMinute?.let { w.int32(3, it) }
        freezeReason?.let { w.int32(4, it) }
        startFreeze?.let { w.uint64(5, it) }
    }.toByteArray()
}
