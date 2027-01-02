package dev.bingley.joinboard.client.manager

import com.google.gson.GsonBuilder
import com.google.gson.JsonSyntaxException
import com.google.gson.reflect.TypeToken
import dev.bingley.joinboard.client.config.ConfigManager
import dev.bingley.joinboard.client.data.ServerHistoryEntry
import dev.bingley.joinboard.client.data.ServerJoinResult
import net.fabricmc.loader.api.FabricLoader
import org.slf4j.LoggerFactory
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

object ServerHistoryManager {
    private var servers = mutableListOf<ServerHistoryEntry>()
    private val listType = object : TypeToken<MutableList<ServerHistoryEntry>>() {}.type
    private val gson = GsonBuilder()
        .setPrettyPrinting()
        .create()
    private val filePath = FabricLoader.getInstance().configDir.resolve("joinboard/history.json")
    private val LOGGER = LoggerFactory.getLogger("joinboard")

    fun load() {
        // Load history from disk
        if (Files.exists(filePath)) {
            try {
                val data = Files.readString(filePath)
                val loaded: MutableList<ServerHistoryEntry>? = gson.fromJson(data, listType)
                servers = loaded ?: mutableListOf()
            } catch (e: JsonSyntaxException) {
                LOGGER.warn("Failed to load history from JSON.", e)
                return
            } catch (e: IOException) {
                LOGGER.warn("Failed to read server history.", e)
                return
            }
        }
    }

    fun save() {
        checkHistoryLimit()

        // Save history to disk
        Files.createDirectories(filePath.parent)
        val dataToSave = gson.toJson(servers)
        val tempPath = filePath.resolveSibling("${filePath.fileName}.tmp")

        try {
            Files.writeString(tempPath, dataToSave)
        } catch (e: IOException) {
            LOGGER.warn("Failed to save history to disk.", e)
            return
        }

        // Create backup
        if (Files.exists(filePath)) {
            Files.copy(
                filePath,
                filePath.resolveSibling("${filePath.fileName}.bak"),
                StandardCopyOption.REPLACE_EXISTING
            )
        }

        Files.move(tempPath, filePath, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
    }

    fun recordAttempt(address: String, result: ServerJoinResult) {
        if (!ConfigManager.config.features.serverHistory) return

        val config = ConfigManager.config.serverHistory

        if (!config.record || config.maxHistoryEntries == 0) return

        if ((!config.recordFailedAttempts && result == ServerJoinResult.FAIL) || (!config.recordAbortedAttempts && result == ServerJoinResult.ABORTED)) return

        val time = System.currentTimeMillis()

        if (servers.firstOrNull()?.address != address) {
            // New entry
            val entry = ServerHistoryEntry(address, time, false, mutableMapOf(time to result))
            servers.add(0, entry)
        } else {
            // Combine entry
            val entry = servers.first()
            entry.joinAttempts[time] = result
            entry.lastAttempt = time
        }

        save()
    }

    fun getEntries(): List<ServerHistoryEntry> {
        return servers
    }


    fun remove(entry: ServerHistoryEntry) {
        // Remove a record
        if (servers.remove(entry)) {
            save()
        }
    }

    fun clear() {
        // Remove all non-persistent records
        servers.removeAll { !it.persistent }
        save()
    }

    fun checkHistoryLimit() {
        val limit = ConfigManager.HANDLER.instance().serverHistory.maxHistoryEntries

        repeat(getRemovalCount(limit)) {
            val index = servers.indexOfLast { !it.persistent }
            servers.removeAt(index)
        }
    }

    fun getRemovalCount(limit: Int): Int {
        if (limit == -1) return 0

        val regularEntries = servers.count { !it.persistent }

        return (regularEntries - limit).coerceAtLeast(0)
    }
}