package com.project666.server

import java.io.ByteArrayOutputStream

/** Native-confirmed CG_ENTER_SCENE_OK payload (message ID 33). */
data class CgEnterSceneOkPayload(
    val isOk: Int? = null,
    val okCount: Int? = null,
    val noticeTip: String? = null,
    val noticeCon: String? = null,
    val resType: String? = null,
    val resSubType: String? = null,
    val resData: Int? = null,
    val resVersion: Int? = null
) {
    fun toPayload(): ByteArray = Writer().also { w ->
        isOk?.let { w.int32(1, it) }
        okCount?.let { w.int32(2, it) }
        noticeTip?.let { w.string(3, it) }
        noticeCon?.let { w.string(4, it) }
        resType?.let { w.string(5, it) }
        resSubType?.let { w.string(6, it) }
        resData?.let { w.int32(7, it) }
        resVersion?.let { w.int32(8, it) }
    }.bytes()

    private class Writer {
        private val out = ByteArrayOutputStream()
        fun int32(field: Int, value: Int) { varint((field shl 3).toLong()); varint(value.toLong()) }
        fun string(field: Int, value: String) {
            val data = value.toByteArray(Charsets.UTF_8)
            varint(((field shl 3) or 2).toLong())
            varint(data.size.toLong())
            out.write(data)
        }
        fun bytes() = out.toByteArray()
        private fun varint(input: Long) {
            var value = input
            while ((value and -128L) != 0L) {
                out.write((value.toInt() and 0x7f) or 0x80)
                value = value ushr 7
            }
            out.write(value.toInt() and 0x7f)
        }
    }
}
