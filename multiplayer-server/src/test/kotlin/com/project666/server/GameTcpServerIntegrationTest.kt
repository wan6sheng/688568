package com.project666.server

import java.net.ServerSocket
import java.net.Socket
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class GameTcpServerIntegrationTest {
    @Test
    fun localTestAccountCanLoginCreateAndSelectRoleOverTcp() {
        val port = ServerSocket(0).use { it.localPort }
        GameTcpServer(port = port, bindHost = "127.0.0.1", allowLocalTestLogin = true).start()

        val socket = connectEventually(port)
        socket.use { client ->
            client.soTimeout = 5_000
            val input = client.getInputStream()
            val output = client.getOutputStream()

            output.write(GamePacketCodec.encode(1, CgLogin(
                accountName = "integration-account",
                token = "local-test-token"
            ).toPayload()))
            output.flush()

            val login = GamePacketCodec.decode(readFrame(input))
            assertEquals(2, login.messageId)
            val loginRet = GcLoginRetDecoder.decode(login.payload)
            assertEquals(0, loginRet.result)
            assertTrue(loginRet.roleGuids.isEmpty())

            output.write(GamePacketCodec.encode(23, CgCreateRole(
                name = "IntegrationHero",
                sex = 1,
                profession = 2,
                defaultHairVisual = 3,
                defaultFaceVisual = 4,
                defaultBodyVisual = 5
            ).toPayload()))
            output.flush()

            val created = GamePacketCodec.decode(readFrame(input))
            assertEquals(26, created.messageId)
            val createdRole = RoleResponseDecoders.decodeCreate(created.payload)
            assertEquals(0, createdRole.createResult)
            assertEquals("IntegrationHero", createdRole.name)
            val roleGuid = assertNotNull(createdRole.guid)

            output.write(GamePacketCodec.encode(24, CgSelectRole(roleGuid = roleGuid).toPayload()))
            output.flush()

            val selected = GamePacketCodec.decode(readFrame(input))
            assertEquals(25, selected.messageId)
            val selectedRole = RoleResponseDecoders.decodeSelect(selected.payload)
            assertEquals(0, selectedRole.result)
            assertEquals(roleGuid, selectedRole.playerGuid)
        }
    }


    @Test
    fun heartbeatRequestReceivesProtocolHeartbeatResponse() {
        val port = ServerSocket(0).use { it.localPort }
        GameTcpServer(port = port, bindHost = "127.0.0.1", allowLocalTestLogin = true).start()
        connectEventually(port).use { client ->
            client.soTimeout = 5_000
            val requestTime = 1_735_689_600_123L
            client.getOutputStream().write(
                GamePacketCodec.encode(3, XxRequestHeartbeat(ansiTime = 1_735_689_600, ansiMillisecondsTime = requestTime).toPayload())
            )
            client.getOutputStream().flush()
            val packet = GamePacketCodec.decode(readFrame(client.getInputStream()))
            assertEquals(4, packet.messageId)
            val response = decodeHeartbeatResponse(packet.payload)
            assertEquals(requestTime, response.first)
            assertTrue((response.second ?: 0L) > 0L)
        }
    }

    private fun decodeHeartbeatResponse(payload: ByteArray): Pair<Long?, Long?> {
        val reader = GameProtoReader(payload)
        var ansi: Long? = null
        var tick: Long? = null
        while (!reader.done()) {
            val tag = reader.varint().toInt()
            when (tag ushr 3) {
                1 -> { reader.expect(tag, 0); ansi = reader.varint() }
                2 -> { reader.expect(tag, 0); tick = reader.varint() }
                else -> reader.skip(tag and 7)
            }
        }
        return ansi to tick
    }

    private fun connectEventually(port: Int): Socket {
        var last: Exception? = null
        repeat(40) {
            try {
                return Socket("127.0.0.1", port)
            } catch (e: Exception) {
                last = e
                Thread.sleep(50)
            }
        }
        throw AssertionError("TCP test server did not start on port $port", last)
    }

    private fun readFrame(input: java.io.InputStream): ByteArray {
        val header = ByteArray(4)
        readFully(input, header)
        val length = GamePacketCodec.readIntBigEndian(header, 0)
        require(length in GamePacketCodec.HEADER_SIZE..GamePacketCodec.MAX_PACKET_SIZE)
        return header + ByteArray(length - 4).also { readFully(input, it) }
    }

    private fun readFully(input: java.io.InputStream, target: ByteArray) {
        var offset = 0
        while (offset < target.size) {
            val count = input.read(target, offset, target.size - offset)
            if (count < 0) throw java.io.EOFException("server closed before full frame arrived")
            offset += count
        }
    }
}
