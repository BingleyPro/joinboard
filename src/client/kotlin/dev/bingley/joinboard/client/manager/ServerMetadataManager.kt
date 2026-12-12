package dev.bingley.joinboard.client.manager

import dev.bingley.joinboard.client.data.ServerMetadata
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import net.fabricmc.loader.api.FabricLoader
import java.nio.file.Files

object ServerMetadataManager {
    private var metadata = mutableMapOf<String, ServerMetadata>()
    private val mapType = object : TypeToken<MutableMap<String, ServerMetadata>>() {}.type
    private val gson = GsonBuilder()
        .setPrettyPrinting()
        .create()
    private val filePath = FabricLoader.getInstance().configDir.resolve("joinboard/servers.json")

    fun load() {
        // Load metadata from disk
        if (Files.exists(filePath)) {
            val data = Files.readString(filePath)
            try {
                metadata = gson.fromJson(data, mapType)
            } catch (e: Exception) {
                return
            }
        }
    }

    fun save() {
        // Save metadata to disk
        Files.createDirectories(filePath.parent)
        val dataToSave = gson.toJson(metadata)
        Files.writeString(filePath, dataToSave)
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