package dev.bingley.joinboard.client.manager

import com.google.gson.GsonBuilder
import com.google.gson.JsonParser
import com.google.gson.JsonSyntaxException
import com.google.gson.reflect.TypeToken
import dev.bingley.joinboard.client.data.Colour
import dev.bingley.joinboard.client.data.ServerFolder
import net.fabricmc.loader.api.FabricLoader
import org.slf4j.LoggerFactory
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.UUID

object ServerFolderManager {
    private var serverFolders = linkedMapOf<UUID, ServerFolder>()

    private val mapType = object : TypeToken<LinkedHashMap<UUID, ServerFolder>>() {}.type

    private val gson = GsonBuilder()
        .setPrettyPrinting()
        .create()
    private val filePath = FabricLoader.getInstance().configDir.resolve("joinboard/folders.json")
    private val LOGGER = LoggerFactory.getLogger("joinboard")

    fun load() {
        if (Files.notExists(filePath)) {
            serverFolders.clear()
            return
        }

        try {
            val data = Files.readString(filePath)
            val element = JsonParser.parseString(data)

            if (!element.isJsonObject) {
                LOGGER.warn("Invalid server folder format.")
                return
            }

            val json = element.asJsonObject

            if (json.isEmpty) {
                serverFolders.clear()
                return
            }

            val loaded: LinkedHashMap<UUID, ServerFolder>? = gson.fromJson(json, mapType)
            serverFolders = loaded ?: return
        } catch (e: JsonSyntaxException) {
            LOGGER.warn("Failed to load folders from JSON.", e)
            return
        } catch (e: IOException) {
            LOGGER.warn("Failed to read server folders.", e)
            return
        } catch (e: IllegalArgumentException) {
            LOGGER.warn("Invalid UUID conversion.", e)
            return
        }
    }

    fun save(): Boolean {
        try {
            Files.createDirectories(filePath.parent)
            val dataToSave = gson.toJson(serverFolders)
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
            LOGGER.warn("Failed to save folders to disk.", e)
            return false
        }
        return true
    }

    fun getFolders(): List<ServerFolder> {
        return serverFolders.values.toList()
    }

    fun getFolder(id: UUID): ServerFolder? {
        return serverFolders[id]
    }

    fun createFolder(name: String): ServerFolder? {
        // Validate name
        val validatedName = name.trim()

        if (validatedName.isEmpty() || validatedName.length > 32) return null

        val folder = ServerFolder(name = validatedName)

        serverFolders[folder.id] = folder

        save()
        return folder
    }

    fun deleteFolder(id: UUID) {
        serverFolders.remove(id)
        ServerMetadataManager.unassignFolder(id)
        save()
    }

    fun renameFolder(id: UUID, name: String) {
        serverFolders[id]?.name = name

        save()
    }

    fun toggleCollapsed(id: UUID) {
        serverFolders[id]?.let {
            it.collapsed = !it.collapsed
        }

        save()
    }

    fun setColour(id: UUID, colour: Colour?) {
        serverFolders[id]?.let {
            it.colour = colour
        }

        save()
    }
}