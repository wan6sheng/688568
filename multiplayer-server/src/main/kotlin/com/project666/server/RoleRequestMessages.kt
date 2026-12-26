package com.project666.server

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
