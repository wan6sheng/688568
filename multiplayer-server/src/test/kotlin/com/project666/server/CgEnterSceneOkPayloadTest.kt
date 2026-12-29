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

    @Test
    fun encodesAllNativeConfirmedAckTags() {
        val payload = CgEnterSceneOkPayload(
            isOk = 1,
            okCount = 2,
            noticeTip = "a",
            noticeCon = "b",
            resType = "c",
            resSubType = "d",
            resData = 3,
            resVersion = 4
        ).toPayload()
        assertContentEquals(
            byteArrayOf(
                0x08, 0x01, 0x10, 0x02,
                0x1a, 0x01, 0x61,
                0x22, 0x01, 0x62,
                0x2a, 0x01, 0x63,
                0x32, 0x01, 0x64,
                0x38, 0x03, 0x40, 0x04
            ),
            payload
        )
    }
}
