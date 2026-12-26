package com.project666.server

/**
 * Minimal GC_LOGIN_RET for a local test account with no saved roles.
 * The client constructor initializes every repeated role list to an empty List.
 */
data class GcLoginRetPayload(val result: Int = 0) {
    fun toPayload(): ByteArray = GameProtoWriter().also { it.int32(1, result) }.toByteArray()
}
