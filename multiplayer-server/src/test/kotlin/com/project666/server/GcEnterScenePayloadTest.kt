package com.project666.server

import kotlin.test.Test
import kotlin.test.assertEquals

class GcEnterScenePayloadTest {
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
