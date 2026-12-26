package com.project666.server

data class CgCreateRole(
    val name: String? = null,
    val sex: Int? = null,
    val profession: Int? = null,
    val defaultHairVisual: Int? = null,
    val defaultFaceVisual: Int? = null,
    val defaultBodyVisual: Int? = null,
    val activationCode: String? = null,
    val storyMode: Int? = null,
    val agentAdParamId: String? = null,
    val agentAdParamChannel: String? = null,
    val packageName: String? = null,
    val ornamentVisible: Boolean? = null
)

object CgCreateRoleDecoder {
    fun decode(payload: ByteArray): CgCreateRole {
        val r = GameProtoReader(payload)
        var name: String? = null
        var sex: Int? = null
        var profession: Int? = null
        var hair: Int? = null
        var face: Int? = null
        var body: Int? = null
        var activation: String? = null
        var storyMode: Int? = null
        var adId: String? = null
        var adChannel: String? = null
        var packageName: String? = null
        var ornamentVisible: Boolean? = null
        while (!r.done()) {
            val tag = r.varint().toInt()
            require(tag != 0) { "invalid CG_CREATE_ROLE tag" }
            when (tag ushr 3) {
                1 -> { r.expect(tag, 2); name = r.string() }
                2 -> { r.expect(tag, 0); sex = r.varint().toInt() }
                3 -> { r.expect(tag, 0); profession = r.varint().toInt() }
                4 -> { r.expect(tag, 0); hair = r.varint().toInt() }
                5 -> { r.expect(tag, 0); face = r.varint().toInt() }
                6 -> { r.expect(tag, 0); body = r.varint().toInt() }
                7 -> { r.expect(tag, 2); activation = r.string() }
                8 -> { r.expect(tag, 0); storyMode = r.varint().toInt() }
                9 -> { r.expect(tag, 2); adId = r.string() }
                10 -> { r.expect(tag, 2); adChannel = r.string() }
                11 -> { r.expect(tag, 2); packageName = r.string() }
                12 -> { r.expect(tag, 0); ornamentVisible = r.varint() != 0L }
                else -> r.skip(tag and 7)
            }
        }
        return CgCreateRole(name, sex, profession, hair, face, body, activation,
            storyMode, adId, adChannel, packageName, ornamentVisible)
    }
}

data class CgSelectRole(
    val roleGuid: Long? = null,
    val agentAdParamId: String? = null,
    val agentAdParamChannel: String? = null,
    val packageName: String? = null
)

object CgSelectRoleDecoder {
    fun decode(payload: ByteArray): CgSelectRole {
        val r = GameProtoReader(payload)
        var guid: Long? = null
        var adId: String? = null
        var adChannel: String? = null
        var packageName: String? = null
        while (!r.done()) {
            val tag = r.varint().toInt()
            require(tag != 0) { "invalid CG_SELECT_ROLE tag" }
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

data class LocalTestRole(
    val guid: Long,
    val name: String,
    val sex: Int,
    val profession: Int,
    val hairVisual: Int,
    val faceVisual: Int,
    val bodyVisual: Int,
    val level: Int = 1,
    val createRoleTime: Long = System.currentTimeMillis()
)

data class GcCreateRoleRetPayload(val role: LocalTestRole, val createResult: Int = 0) {
    fun toPayload(): ByteArray = GameProtoWriter().also { w ->
        w.int32(1, createResult)
        w.string(2, role.name)
        w.int32(3, role.sex)
        w.int32(4, role.profession)
        w.uint64(5, role.guid)
        w.int32(6, role.hairVisual)
        w.int32(7, role.faceVisual)
        w.int32(8, role.bodyVisual)
        w.uint64(9, role.createRoleTime)
    }.toByteArray()
}

data class GcSelectRoleRetPayload(
    val playerGuid: Long,
    val result: Int = 0,
    val freezeMinute: Int = 0,
    val freezeReason: Int = 0,
    val startFreeze: Long = 0
) {
    fun toPayload(): ByteArray = GameProtoWriter().also { w ->
        w.int32(1, result)
        w.uint64(2, playerGuid)
        w.int32(3, freezeMinute)
        w.int32(4, freezeReason)
        w.uint64(5, startFreeze)
    }.toByteArray()
}
