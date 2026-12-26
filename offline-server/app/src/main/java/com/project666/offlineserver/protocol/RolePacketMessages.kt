package com.project666.offlineserver.protocol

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
