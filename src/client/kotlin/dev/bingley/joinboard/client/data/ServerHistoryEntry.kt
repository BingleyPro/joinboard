package dev.bingley.joinboard.client.data

data class ServerHistoryEntry (
    val address: String,
    var lastAttempt: Long,
    var persistent: Boolean = false,
    val joinAttempts: MutableMap<Long, ServerJoinResult> = mutableMapOf()
) {
    val attemptCount: Int
        get() = joinAttempts.size

    val successCount: Int
        get() = joinAttempts.values.count {
            it == ServerJoinResult.SUCCESS
        }
}