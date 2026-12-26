package com.project666.server

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

class GameRoleMessagesTest {
    @Test
    fun createRoleEncodesAndDecodesRecoveredFields() {
        val request = CgCreateRole(
            name = "测试角色", sex = 1, profession = 3,
            defaultHairVisual = 11, defaultFaceVisual = 12, defaultBodyVisual = 13,
            activationCode = "local", storyMode = 1, agentAdParamId = "ad",
            agentAdParamChannel = "channel", packageName = "com.test.game",
            ornamentVisible = false
        )
        assertEquals(request, CgCreateRoleDecoder.decode(request.toPayload()))
        val bytes = request.toPayload()
        assertEquals(0x0a, bytes[0].toInt() and 0xff)
    }

    @Test
    fun selectRoleEncodesAndDecodesGuidAndOptionalMetadata() {
        val request = CgSelectRole(0x1234L, "ad", "channel", "com.test.game")
        assertEquals(request, CgSelectRoleDecoder.decode(request.toPayload()))
        assertContentEquals(byteArrayOf(0x08, 0xB4.toByte(), 0x24), CgSelectRole(0x1234L).toPayload())
    }

    @Test
    fun buildsCreateAndSelectRoleResponsesWithRecoveredTags() {
        val created = GcCreateRoleRet(
            createResult = 0, name = "Tester", sex = 1, profession = 2,
            guid = 300L, hairVisual = 4, faceVisual = 5, bodyVisual = 6,
            createRoleTime = 1_700_000_000L
        ).toPayload()
        assertContentEquals(byteArrayOf(0x08, 0x00, 0x12, 0x06, 0x54, 0x65, 0x73, 0x74, 0x65, 0x72), created.copyOfRange(0, 10))
        val selected = GcSelectRoleRet(result = 0, playerGuid = 300L).toPayload()
        assertContentEquals(byteArrayOf(0x08, 0x00, 0x10, 0xAC.toByte(), 0x02), selected)
    }
}
