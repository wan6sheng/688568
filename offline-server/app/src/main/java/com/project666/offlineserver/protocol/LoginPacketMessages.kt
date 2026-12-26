package com.project666.offlineserver.protocol

/**
 * GC_LOGIN_RET for a local test account. Repeated role lists are serialized
 * in parallel, as the client expects one value per role in each list.
 */
data class GcLoginRetPayload(
    val roles: List<LocalTestRole> = emptyList(),
    val result: Int = 0
) {
    fun toPayload(): ByteArray = GameProtoWriter().also { w ->
        w.int32(1, result)
        roles.forEach { role ->
            w.uint64(6, role.guid)
            w.string(7, role.name)
            w.int32(8, role.profession)
            w.int32(9, role.level)
            w.int32(10, role.sex)
            w.int32(11, role.hairVisual)
            w.int32(12, role.faceVisual)
            w.int32(13, 0) // weapon visual
            w.int32(14, 0) // talisman visual
            w.int32(15, role.bodyVisual)
        }
    }.toByteArray()
}
