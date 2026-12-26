package com.project666.server

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GameServerListParserTest {
    @Test
    fun parsesSevenColumnTabDelimitedServerRecord() {
        val entry = GameServerListParser.parsePrimaryLine("12\t3401\tTest World\t192.0.2.10\t19001\t1\t0")
        assertEquals(12, entry?.serverIndex)
        assertEquals(3401, entry?.worldId)
        assertEquals("Test World", entry?.serverName)
        assertEquals("192.0.2.10", entry?.ip)
        assertEquals(19001, entry?.port)
        assertEquals(1, entry?.iconState)
        assertEquals(0, entry?.textState)
    }

    @Test
    fun appliesSeparateIpv6RecordByServerIndex() {
        val entry = GameServerListParser.parsePrimaryLine("12\t3401\tTest\t192.0.2.10\t19001\t1\t0")!!
        val merged = GameServerListParser.applyIpv6(listOf(entry), listOf("12\t2001:db8::10"))
        assertEquals("2001:db8::10", merged.single().ipv6)
    }

    @Test
    fun rejectsMalformedRows() {
        assertNull(GameServerListParser.parsePrimaryLine("12\t3401\tshort"))
        assertNull(GameServerListParser.parseIpv6Line("bad\t2001:db8::1"))
    }
}
