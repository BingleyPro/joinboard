package dev.bingley.joinboard.client.config.data

class ServerHistoryConfig {
    var record = true
    var recordFailedAttempts = true
    var recordAbortedAttempts = true
    var maxHistoryEntries: Int = 50
    var maxTooltipEntries: Int = 10
    var alwaysCombineAttempts = false
    var showAttemptCount = true
    var persistentEntryIndicator = true
}