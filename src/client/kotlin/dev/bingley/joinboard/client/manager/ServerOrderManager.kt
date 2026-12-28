package dev.bingley.joinboard.client.manager

import com.google.gson.GsonBuilder
import com.google.gson.JsonParser
import com.google.gson.JsonSyntaxException
import com.google.gson.reflect.TypeToken
import net.fabricmc.loader.api.FabricLoader
import org.slf4j.LoggerFactory
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.Collections
import java.util.UUID

object ServerOrderManager {
    private var order = mutableListOf<UUID>()

    private val listType = object : TypeToken<MutableList<UUID>>() {}.type

    private val gson = GsonBuilder()
        .setPrettyPrinting()
        .create()
    private val filePath = FabricLoader.getInstance().configDir.resolve("joinboard/order.json")
    private val LOGGER = LoggerFactory.getLogger("joinboard")

    private var loadedSuccessfully = false

    fun load() {
        loadedSuccessfully = false

        if (Files.notExists(filePath)) {
            order.clear()
            loadedSuccessfully = true
            return
        }

        try {
            val data = Files.readString(filePath)
            val element = JsonParser.parseString(data)

            if (!element.isJsonArray) {
                LOGGER.warn("Invalid order format.")
                return
            }

            val json = element.asJsonArray

            if (json.isEmpty) {
                order.clear()
                loadedSuccessfully = true
                return
            }

            val loaded: MutableList<UUID>? = gson.fromJson(json,
                listType
            )
            order = loaded ?: return
        } catch (e: JsonSyntaxException) {
            LOGGER.warn("Failed to load order from JSON.", e)
            return
        } catch (e: IOException) {
            LOGGER.warn("Failed to read order.", e)
            return
        } catch (e: IllegalArgumentException) {
            LOGGER.warn("Invalid UUID conversion.", e)
            return
        }

        loadedSuccessfully = true
    }

    fun save(): Boolean {
        if (!loadedSuccessfully) return false

        try {
            Files.createDirectories(filePath.parent)
            val dataToSave = gson.toJson(order)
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
            LOGGER.warn("Failed to save order to disk.", e)
            return false
        }
        return true
    }

    fun getOrder(): List<UUID> {
        return order.toList()
    }

    fun add(id: UUID) {
        if (id !in order) order.add(id)
    }

    fun remove(id: UUID) {
        order.remove(id)
    }

    fun insertBefore(id: UUID, targetId: UUID) {
        if (id == targetId) return

        order.remove(id)

        val index = order.indexOf(targetId)

        if (index == -1) {
            order.add(id)
        } else {
            order.add(index, id)
        }
    }

    fun move(id: UUID, index: Int) {
        if (!order.remove(id)) return

        order.add(index.coerceIn(0, order.size), id)
    }

    fun sync(serverIds: List<UUID>) {
        val folderIds = ServerFolderManager.getFolders().map { it.id }
        val validIds = (serverIds + folderIds).toSet()

        val newOrder = (order.filter { it in validIds } + validIds).distinct()

        if (newOrder != order) {
            order = newOrder.toMutableList()
            save()
        }
    }

    private fun getParentFolderId(id: UUID): UUID? {
        val folderId = ServerMetadataManager.getMetadata(id)?.folderId

        return folderId?.takeIf { ServerFolderManager.getFolder(it) != null }
    }

    fun getSiblings(id: UUID): List<UUID> {
        val parentId = getParentFolderId(id)

        return order.filter { getParentFolderId(it) == parentId }
    }

    fun moveUp(id: UUID) {
        moveBy(id, -1)
    }

    fun moveDown(id: UUID) {
        moveBy(id, 1)
    }

    private fun moveBy(id: UUID, offset: Int) {
        val siblings = getSiblings(id)
        val index = siblings.indexOf(id)
        if (index == -1 ) return

        val target = siblings.getOrNull(index + offset) ?: return

        val pos1 = order.indexOf(id)
        val pos2 = order.indexOf(target)

        Collections.swap(order, pos1, pos2)
        save()
    }

    fun canMoveUp(id: UUID): Boolean {
        val siblings = getSiblings(id)
        val index = siblings.indexOf(id)

        return index > 0
    }

    fun canMoveDown(id: UUID): Boolean {
        val siblings = getSiblings(id)
        val index = siblings.indexOf(id)

        return index != -1 && index < siblings.lastIndex
    }
}