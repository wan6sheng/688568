package com.project666.server

import kotlin.test.Test
import kotlin.test.assertContentEquals

class CgEnterSceneOkPayloadTest {
    @Test
    fun encodesSceneReadyAcknowledgementFields() {
        val payload = CgEnterSceneOk(
            isOk = 1,
            okCount = 2,
            noticeTip = "go",
            resourceData = 7
        ).toPayload()
        assertContentEquals(
            byteArrayOf(0x08, 0x01, 0x10, 0x02, 0x1A, 0x02, 0x67, 0x6F, 0x38, 0x07),
            payload
        )
    }
}
