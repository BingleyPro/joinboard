package dev.bingley.joinboard.client.manager

import dev.bingley.joinboard.client.data.ServerMetadata
import com.google.gson.GsonBuilder
import com.google.gson.JsonSyntaxException
import com.google.gson.reflect.TypeToken
import net.fabricmc.loader.api.FabricLoader
import org.slf4j.LoggerFactory
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

object ServerMetadataManager {
    private var metadata = mutableMapOf<String, ServerMetadata>()
    private val mapType = object : TypeToken<MutableMap<String, ServerMetadata>>() {}.type
    private val gson = GsonBuilder()
        .setPrettyPrinting()
        .create()
    private val filePath = FabricLoader.getInstance().configDir.resolve("joinboard/servers.json")
    private val LOGGER = LoggerFactory.getLogger("joinboard")

    fun load() {
        // Load metadata from disk
        if (Files.exists(filePath)) {
            try {
                val data = Files.readString(filePath)
                val loaded: MutableMap<String, ServerMetadata>? = gson.fromJson(data, mapType)
                metadata = loaded ?: mutableMapOf()
            } catch (e: JsonSyntaxException) {
                LOGGER.warn("Failed to load metadata from JSON.", e)
                return
            } catch (e: IOException) {
                LOGGER.warn("Failed to read server history.", e)
                return
            }
        }
    }

    fun save() {
        // Save metadata to disk

        Files.createDirectories(filePath.parent)
        val dataToSave = gson.toJson(metadata)
        val tempPath = filePath.resolveSibling("${filePath.fileName}.tmp")

        try {
            Files.writeString(tempPath, dataToSave)
        } catch (e: IOException) {
            LOGGER.warn("Failed to save metadata to disk.", e)
            return
        }

        // Create backup
        if (Files.exists(filePath)) {
            Files.copy(filePath, filePath.resolveSibling("${filePath.fileName}.bak"), StandardCopyOption.REPLACE_EXISTING)
        }

        Files.move(tempPath, filePath, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
    }

    fun getMetadata(address: String): ServerMetadata? {
        // Get existing metadata record
        return metadata[address]
    }

    fun getOrCreateMetadata(address: String): ServerMetadata {
        // Get or create metadata record
        return metadata.getOrPut(address) {
            ServerMetadata(address)
        }
    }

    fun removeMetadata(address: String) {
        // Remove metadata record
        metadata.remove(address)
    }
}