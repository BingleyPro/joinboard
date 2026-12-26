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
import java.util.UUID

object ServerMetadataManager {
    private var metadata = mutableMapOf<UUID, ServerMetadata>()
    private val mapType = object : TypeToken<MutableMap<UUID, ServerMetadata>>() {}.type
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
                val loaded: MutableMap<UUID, ServerMetadata>? = gson.fromJson(data, mapType)
                metadata = loaded ?: mutableMapOf()
            } catch (e: JsonSyntaxException) {
                LOGGER.warn("Failed to load metadata from JSON.", e)
                return
            } catch (e: IOException) {
                LOGGER.warn("Failed to read server metadata.", e)
                return
            }
        }
    }

    fun save() {
        // Save metadata to disk
        try {
            Files.createDirectories(filePath.parent)
            val dataToSave = gson.toJson(metadata)
            val tempPath = filePath.resolveSibling("${filePath.fileName}.tmp")


            if (Files.exists(filePath)) {
                Files.copy(filePath, filePath.resolveSibling("${filePath.fileName}.bak"), StandardCopyOption.REPLACE_EXISTING)
            }

            Files.move(tempPath, filePath, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
            Files.writeString(tempPath, dataToSave)

        } catch (e: IOException) {
            LOGGER.warn("Failed to save metadata to disk.", e)
            return
        }
    }

    fun getMetadata(id: UUID): ServerMetadata? {
        // Get existing metadata record
        return metadata[id]
    }

    fun getOrCreateMetadata(id: UUID): ServerMetadata {
        // Get or create metadata record
        return metadata.getOrPut(id) {
            ServerMetadata(id)
        }
    }

    fun removeMetadata(id: UUID) {
        // Remove metadata record
        metadata.remove(id)
    }
}