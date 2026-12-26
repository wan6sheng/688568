package com.project666.server

import kotlin.test.Test
import kotlin.test.assertContentEquals

class RoleRequestPayloadTest {
    @Test
    fun encodesCreateRoleTagsAndOptionalFalse() {
        val payload = CgCreateRole(
            name = "Test",
            sex = 1,
            profession = 2,
            ornamentVisible = false
        ).toPayload()
        assertContentEquals(
            byteArrayOf(
                0x0A, 0x04, 0x54, 0x65, 0x73, 0x74,
                0x10, 0x01,
                0x18, 0x02,
                0x60, 0x00
            ),
            payload
        )
    }

    @Test
    fun encodesSelectRoleGuidAndPackage() {
        val payload = CgSelectRole(roleGuid = 150, packageName = "p").toPayload()
        assertContentEquals(
            byteArrayOf(0x08, 0x96.toByte(), 0x01, 0x22, 0x01, 0x70),
            payload
        )
    }
}
