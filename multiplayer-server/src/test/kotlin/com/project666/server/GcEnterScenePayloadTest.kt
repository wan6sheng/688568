package com.project666.server

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

class GcEnterScenePayloadTest {
    @Test
    fun emitsNativeConfirmedFieldTagsAndWireTypes() {
        val payload = GcEnterScenePayload(
            sceneClass = 1,
            sceneInstance = 2,
            sceneInstanceCount = 3,
            sceneActivation = listOf(4, 5),
            mainPlayerServerId = 6,
            posX = 1.0f,
            posZ = -2.0f,
            posY = 0.5f,
            createRoleTime = 7L,
            shenwuTier = 8,
            serverVersion = "v",
            serverCompilerDateTime = "d",
            worldBossLevel = 9
        ).toPayload()
        val golden = byteArrayOf(
            0x08, 0x01, 0x10, 0x02, 0x18, 0x03,
            0x20, 0x04, 0x20, 0x05, 0x28, 0x06,
            0x35, 0x00, 0x00, 0x80.toByte(), 0x3f,
            0x3d, 0x00, 0x00, 0x00, 0xc0.toByte(),
            0x45, 0x00, 0x00, 0x00, 0x3f,
            0x48, 0x07, 0x50, 0x08,
            0x5a, 0x01, 0x76, 0x62, 0x01, 0x64,
            0x68, 0x09
        )
        assertContentEquals(golden, payload)
    }

    @Test
    fun encodesRecoveredSceneFieldsAndRoundTripsThroughFrameCodec() {
        val expected = GcEnterScenePayload(
            sceneClass = 101,
            sceneInstance = 7,
            sceneInstanceCount = 1,
            sceneActivation = listOf(11, 12),
            mainPlayerServerId = 9001,
            posX = 12.5f,
            posZ = -4.25f,
            posY = 2.0f,
            createRoleTime = 1_735_689_600L,
            shenwuTier = 0,
            serverVersion = "local-test",
            serverCompilerDateTime = "2026-12-29",
            worldBossLevel = 1
        )
        val payload = expected.toPayload()
        val decoded = GcEnterSceneDecoder.decode(payload)
        assertEquals(expected.sceneClass, decoded.sceneClass)
        assertEquals(expected.sceneInstance, decoded.sceneInstance)
        assertEquals(expected.sceneInstanceCount, decoded.sceneInstanceCount)
        assertEquals(expected.sceneActivation, decoded.sceneActivation)
        assertEquals(expected.mainPlayerServerId, decoded.mainPlayerServerId)
        assertEquals(expected.posX, decoded.posX)
        assertEquals(expected.posZ, decoded.posZ)
        assertEquals(expected.posY, decoded.posY)
        assertEquals(expected.createRoleTime, decoded.createRoleTime)
        assertEquals(expected.serverVersion, decoded.serverVersion)
        assertEquals(expected.serverCompilerDateTime, decoded.serverCompilerDateTime)
        assertEquals(expected.worldBossLevel, decoded.worldBossLevel)

        val frame = GamePacketCodec.encode(32, payload)
        val packet = GamePacketCodec.decode(frame)
        assertEquals(32, packet.messageId)
        assertEquals(payload.toList(), packet.payload.toList())
    }
}
