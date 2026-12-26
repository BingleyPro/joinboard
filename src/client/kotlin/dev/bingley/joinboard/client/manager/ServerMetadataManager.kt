package dev.bingley.joinboard.client.manager

import dev.bingley.joinboard.client.data.ServerMetadata
import com.google.gson.GsonBuilder
import com.google.gson.JsonParser
import com.google.gson.JsonSyntaxException
import com.google.gson.reflect.TypeToken
import dev.bingley.joinboard.client.data.LegacyServerMetadata
import dev.bingley.joinboard.client.extension.ServerDataExtension
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.multiplayer.ServerList
import org.slf4j.LoggerFactory
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.UUID

object ServerMetadataManager {
    private var metadata = mutableMapOf<UUID, ServerMetadata>()
    private var legacyMetadata = mutableMapOf<String, LegacyServerMetadata>()

    private val mapType = object : TypeToken<MutableMap<UUID, ServerMetadata>>() {}.type
    private val legacyMapType = object : TypeToken<MutableMap<String, LegacyServerMetadata>>() {}.type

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

                val json = JsonParser.parseString(data).asJsonObject

                if (json.isEmpty) {
                    metadata = mutableMapOf()
                    return
                }

                val isLegacy = json.entrySet().all { [_, value] ->
                    value.isJsonObject && value.asJsonObject.has("address")
                }

                if (isLegacy) {
                    // Migrate
                    val loaded: MutableMap<String, LegacyServerMetadata>? = gson.fromJson(data, mapType)
                    legacyMetadata = loaded ?: mutableMapOf()
                } else {
                    val loaded: MutableMap<UUID, ServerMetadata>? = gson.fromJson(data, mapType)
                    metadata = loaded ?: mutableMapOf()
                }
            } catch (e: JsonSyntaxException) {
                LOGGER.warn("Failed to load metadata from JSON.", e)
                return
            } catch (e: IOException) {
                LOGGER.warn("Failed to read server metadata.", e)
                return
            }
        }
    }

    fun save(): Boolean {
        // Save metadata to disk
        try {
            Files.createDirectories(filePath.parent)
            val dataToSave = gson.toJson(metadata)
            val tempPath = filePath.resolveSibling("${filePath.fileName}.tmp")


            if (Files.exists(filePath)) {
                Files.copy(
                    filePath,
                    filePath.resolveSibling("${filePath.fileName}.bak"),
                    StandardCopyOption.REPLACE_EXISTING
                )
            }

            Files.writeString(tempPath, dataToSave)
            Files.move(tempPath, filePath, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)

        } catch (e: IOException) {
            LOGGER.warn("Failed to save metadata to disk.", e)
            return false
        }
        return true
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

    fun migrateLegacyMetadata(servers: ServerList) {
        if (legacyMetadata.isEmpty()) return

        // Save backup
        try {
            Files.createDirectories(filePath.parent)
            Files.copy(filePath, filePath.resolveSibling("servers.json.v1.1.0.bak"))

        } catch (e: IOException) {
            LOGGER.warn("Failed to save metadata to disk.", e)
            return
        }

        for (i in 0 until servers.size()) {
            val server = servers.get(i)

            val oldMetadata = legacyMetadata[server.ip] ?: continue
            val extension = server as ServerDataExtension
            val id = extension.`joinboard$getId`()

            metadata[id] = ServerMetadata(
                id = id,
                pinned = oldMetadata.pinned,
                favourite = oldMetadata.favourite,
                colour = oldMetadata.colour,
                notes = oldMetadata.notes,
                tags = oldMetadata.tags.toMutableList()
            )
        }
    }
}