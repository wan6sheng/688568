package com.project666.server

data class GameServerListEntry(
    val serverIndex: Int,
    val worldId: Int,
    val serverName: String,
    val ip: String,
    val port: Int,
    val iconState: Int,
    val textState: Int,
    val ipv6: String = ""
)

/**
 * Parser for the client's tab-delimited server-list records:
 * index, worldId, name, primary IP, port, iconState, textState.
 * IPv6 records are separate and keyed by serverIndex.
 */
object GameServerListParser {
    fun parsePrimaryLine(line: String): GameServerListEntry? {
        val columns = line.split('\t')
        if (columns.size < 7) return null
        val serverIndex = columns[0].toIntOrNull() ?: return null
        val worldId = columns[1].toIntOrNull() ?: return null
        val port = columns[4].toIntOrNull() ?: return null
        val iconState = columns[5].toIntOrNull() ?: return null
        val textState = columns[6].toIntOrNull() ?: return null
        return GameServerListEntry(
            serverIndex, worldId, columns[2], columns[3], port, iconState, textState
        )
    }

    fun parseIpv6Line(line: String): Pair<Int, String>? {
        val columns = line.split('\t')
        if (columns.size < 2) return null
        val serverIndex = columns[0].toIntOrNull() ?: return null
        return serverIndex to columns[1]
    }

    fun applyIpv6(
        servers: List<GameServerListEntry>,
        ipv6Lines: Iterable<String>
    ): List<GameServerListEntry> {
        val byIndex = ipv6Lines.mapNotNull(::parseIpv6Line).toMap()
        return servers.map { server ->
            server.copy(ipv6 = byIndex[server.serverIndex] ?: server.ipv6)
        }
    }
}
