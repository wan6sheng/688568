package com.project666.server

import kotlin.test.Test
import kotlin.test.assertEquals

class GcEnterSceneDecoderTest {
    @Test
    fun decodesSceneIdsAndFloatCoordinates() {
        val payload = byteArrayOf(
            0x08, 0x01,             // sceneClass
            0x10, 0x02,             // sceneInstance
            0x18, 0x03,             // sceneInstanceCount
            0x35, 0x00, 0x00, 0xC0.toByte(), 0x3F, // posX = 1.5f
            0x3D, 0x00, 0x00, 0x20, 0x40,         // posZ = 2.5f
            0x45, 0x00, 0x00, 0x80.toByte(), 0xBF.toByte() // posY = -1.0f
        )
        val decoded = GcEnterSceneDecoder.decode(payload)
        assertEquals(1, decoded.sceneClass)
        assertEquals(2, decoded.sceneInstance)
        assertEquals(3, decoded.sceneInstanceCount)
        assertEquals(1.5f, decoded.posX)
        assertEquals(2.5f, decoded.posZ)
        assertEquals(-1.0f, decoded.posY)
    }

    @Test
    fun decodesRepeatedSceneActivationValues() {
        val payload = byteArrayOf(0x20, 0x01, 0x20, 0x02, 0x20, 0x03)
        assertEquals(listOf(1, 2, 3), GcEnterSceneDecoder.decode(payload).sceneActivation)
    }
}
