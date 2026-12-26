package com.project666.server

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RolePacketMessagesTest {
    @Test
    fun decodesCreateRoleRequestFields() {
        val payload = GameProtoWriter().also { w ->
            w.string(1, "TestHero")
            w.int32(2, 1)
            w.int32(3, 2)
            w.int32(4, 101)
            w.int32(5, 201)
            w.int32(6, 301)
            w.string(7, "")
            w.int32(8, 0)
            w.string(9, "ad-id")
            w.string(10, "channel")
            w.string(11, "package")
            w.bool(12, true)
        }.toByteArray()
        val role = CgCreateRoleDecoder.decode(payload)
        assertEquals("TestHero", role.name)
        assertEquals(1, role.sex)
        assertEquals(2, role.profession)
        assertEquals(101, role.defaultHairVisual)
        assertEquals(201, role.defaultFaceVisual)
        assertEquals(301, role.defaultBodyVisual)
        assertTrue(role.ornamentVisible == true)
    }

    @Test
    fun decodesSelectRoleGuid() {
        val payload = GameProtoWriter().also { w ->
            w.uint64(1, 123456789L)
            w.string(2, "ad-id")
            w.string(3, "channel")
            w.string(4, "package")
        }.toByteArray()
        assertEquals(123456789L, CgSelectRoleDecoder.decode(payload).roleGuid)
    }

    @Test
    fun buildsRoleCreateAndSelectResponses() {
        val role = LocalTestRole(123L, "TestHero", 1, 2, 101, 201, 301)
        val create = GcCreateRoleRetPayload(role).toPayload()
        val select = GcSelectRoleRetPayload(playerGuid = 123L).toPayload()
        assertTrue(create.isNotEmpty())
        assertTrue(select.isNotEmpty())
        assertEquals(0x08, create[0].toInt() and 0xFF)
        assertEquals(0x08, select[0].toInt() and 0xFF)
    }
}
