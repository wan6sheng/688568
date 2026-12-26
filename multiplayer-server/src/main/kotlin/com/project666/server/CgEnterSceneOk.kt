package com.project666.server

/** CG_ENTER_SCENE_OK, message ID 33. Payload builder only; ID 33 is XOR-transformed. */
data class CgEnterSceneOk(
    val isOk: Int? = null,                       // field 1, int32
    val okCount: Int? = null,                    // field 2, int32
    val noticeTip: String? = null,               // field 3, string
    val noticeContent: String? = null,           // field 4, string
    val resourceType: String? = null,            // field 5, string
    val resourceSubType: String? = null,         // field 6, string
    val resourceData: Int? = null,               // field 7, int32
    val resourceVersion: Int? = null             // field 8, int32
) {
    fun toPayload(): ByteArray = GameProtoWriter().also { w ->
        isOk?.let { w.int32(1, it) }
        okCount?.let { w.int32(2, it) }
        noticeTip?.let { w.string(3, it) }
        noticeContent?.let { w.string(4, it) }
        resourceType?.let { w.string(5, it) }
        resourceSubType?.let { w.string(6, it) }
        resourceData?.let { w.int32(7, it) }
        resourceVersion?.let { w.int32(8, it) }
    }.toByteArray()
}
