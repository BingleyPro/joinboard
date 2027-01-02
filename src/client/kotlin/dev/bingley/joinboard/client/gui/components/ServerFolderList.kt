package dev.bingley.joinboard.client.gui.components

import dev.bingley.joinboard.client.config.ConfigManager
import dev.bingley.joinboard.client.extension.ServerDataExtension
import dev.bingley.joinboard.client.manager.ServerFolderManager
import dev.bingley.joinboard.client.manager.ServerMetadataManager
import dev.bingley.joinboard.client.manager.ServerOrderManager
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList

object ServerFolderList {
    fun groupEntries(entries: MutableList<ServerSelectionList.Entry>, refresh: () -> Unit) {
        if (!ConfigManager.config.features.serverFolders) return
        
        val folders = ServerFolderManager.getFolders()
        val servers = entries.filterIsInstance<ServerSelectionList.OnlineServerEntry>()

        val foldersById = folders.associateBy { it.id }
        val serversById = servers.associateBy { entry ->
            val extension = entry.serverData as ServerDataExtension
            extension.`joinboard$getId`()
        }

        ServerOrderManager.sync(serversById.keys.toList())
        val order = ServerOrderManager.getOrder()

        val orderedServers = order.mapNotNull { serversById[it] }

        val groupedServers = orderedServers.groupBy { entry ->
            val extension = entry.serverData as ServerDataExtension
            val id = extension.`joinboard$getId`()
            val folderId = ServerMetadataManager.getMetadata(id)?.folderId

            folderId?.takeIf { ServerFolderManager.getFolder(it) != null }
        }

        entries.clear()

        val uncategorised = groupedServers[null].orEmpty().toSet()

        for (id in order) {
            val folder = foldersById[id]
            val server = serversById[id]

            if (folder != null) {
                val folderServers = groupedServers[folder.id].orEmpty()
                entries += FolderListEntry(folder, folderServers.size, refresh)

                if (!folder.collapsed) {
                    entries += folderServers
                }
            } else if (server != null) {
                if (server in uncategorised) {
                    entries += server
                }
            }
        }
    }
}