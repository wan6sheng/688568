package com.project666.server

import kotlin.test.Test
import kotlin.test.assertEquals

class SpawnPacketDecodersTest {
    @Test
    fun decodesCoreCharacterBaseAttributes() {
        val payload = byteArrayOf(
            0x08, 0x0A,                         // serverId = 10
            0x10, 0x14,                         // dataId = 20
            0x1D, 0x00, 0x00, 0xC0.toByte(), 0x3F, // posX = 1.5
            0x25, 0x00, 0x00, 0x20, 0x40,      // posZ = 2.5
            0x32, 0x01, 0x41,                   // name = A
            0x50, 0x05,                         // level = 5
            0x58, 0x64,                         // hp = 100
            0x60, 0x32,                         // mp = 50
            0xF5.toByte(), 0x01, 0x00, 0x00, 0x80.toByte(), 0xBF.toByte() // posY = -1
        )
        val decoded = SpawnPacketDecoders.decodeCharBaseAttr(payload)
        assertEquals(10, decoded.serverId)
        assertEquals(20, decoded.dataId)
        assertEquals(1.5f, decoded.posX)
        assertEquals(2.5f, decoded.posZ)
        assertEquals("A", decoded.name)
        assertEquals(5, decoded.curLevel)
        assertEquals(100, decoded.curHp)
        assertEquals(50, decoded.curMp)
        assertEquals(-1.0f, decoded.posY)
    }

    @Test
    fun decodesNestedPlayerSpawn() {
        val base = byteArrayOf(0x08, 0x0A, 0x32, 0x01, 0x41)
        val payload = byteArrayOf(
            0x0A, base.size.toByte(), *base,
            0x10, 0x02,
            0x18, 0x03,
            0x20, 0x96.toByte(), 0x01,
            0x28, 0x04
        )
        val decoded = SpawnPacketDecoders.decodePlayer(payload)
        assertEquals(10, decoded.charBaseAttr?.serverId)
        assertEquals("A", decoded.charBaseAttr?.name)
        assertEquals(2, decoded.sceneInstance)
        assertEquals(3, decoded.sceneClass)
        assertEquals(150L, decoded.guid)
        assertEquals(4, decoded.currentProfession)
    }
}
