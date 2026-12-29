package com.project666.server

import java.io.ByteArrayOutputStream

/**
 * EXPERIMENTAL payload builder for GC_ENTER_SCENE (message ID 32).
 *
 * Important: the APK metadata confirms the 13 CLR field names/types, but the
 * protobuf tag numbers/wire types have not yet been recovered from the native
 * serializer. The 1..13 tags below are a provisional hypothesis used only by
 * the local self-roundtrip test. Do not send this payload to the original
 * client or claim wire compatibility until serializer RVAs are traced.
 *
 * Outer frame/XOR is applied by GamePacketCodec; that layer is separately
 * confirmed for this APK build.
 */
data class GcEnterScenePayload(
    val sceneClass: Int? = null,
    val sceneInstance: Int? = null,
    val sceneInstanceCount: Int? = null,
    val sceneActivation: List<Int> = emptyList(),
    val mainPlayerServerId: Int? = null,
    val posX: Float? = null,
    val posZ: Float? = null,
    val posY: Float? = null,
    val createRoleTime: Long? = null,
    val shenwuTier: Int? = null,
    val serverVersion: String? = null,
    val serverCompilerDateTime: String? = null,
    val worldBossLevel: Int? = null
) {
    fun toPayload(): ByteArray = Writer().also { w ->
        sceneClass?.let { w.int32(1, it) }
        sceneInstance?.let { w.int32(2, it) }
        sceneInstanceCount?.let { w.int32(3, it) }
        sceneActivation.forEach { w.int32(4, it) }
        mainPlayerServerId?.let { w.int32(5, it) }
        posX?.let { w.float32(6, it) }
        posZ?.let { w.float32(7, it) }
        posY?.let { w.float32(8, it) }
        createRoleTime?.let { w.uint64(9, it) }
        shenwuTier?.let { w.int32(10, it) }
        serverVersion?.let { w.string(11, it) }
        serverCompilerDateTime?.let { w.string(12, it) }
        worldBossLevel?.let { w.int32(13, it) }
    }.bytes()

    private class Writer {
        private val out = ByteArrayOutputStream()
        fun int32(field: Int, value: Int) { tag(field, 0); varint(value.toLong()) }
        fun uint64(field: Int, value: Long) { tag(field, 0); varint(value) }
        fun string(field: Int, value: String) {
            val data = value.toByteArray(Charsets.UTF_8)
            tag(field, 2); varint(data.size.toLong()); out.write(data)
        }
        fun float32(field: Int, value: Float) {
            tag(field, 5)
            val bits = value.toRawBits()
            out.write(bits and 0xFF)
            out.write((bits ushr 8) and 0xFF)
            out.write((bits ushr 16) and 0xFF)
            out.write((bits ushr 24) and 0xFF)
        }
        fun bytes() = out.toByteArray()
        private fun tag(field: Int, wire: Int) { varint(((field shl 3) or wire).toLong()) }
        private fun varint(input: Long) {
            var value = input
            while ((value and -128L) != 0L) {
                out.write(((value.toInt() and 0x7F) or 0x80))
                value = value ushr 7
            }
            out.write(value.toInt() and 0x7F)
        }
    }
}
