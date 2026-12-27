package dev.bingley.joinboard.client.gui.components

import dev.bingley.joinboard.client.extension.ServerDataExtension
import dev.bingley.joinboard.client.manager.ServerFolderManager
import dev.bingley.joinboard.client.manager.ServerMetadataManager
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList

object ServerFolderList {
    fun groupEntries(entries: MutableList<ServerSelectionList.Entry>, refresh: () -> Unit) {
        val folders = ServerFolderManager.getFolders()
        val servers = entries.filterIsInstance<ServerSelectionList.OnlineServerEntry>()

        val groupedServers = servers.groupBy { entry ->
            val extension = entry.serverData as ServerDataExtension
            val id = extension.`joinboard$getId`()
            val folderId = ServerMetadataManager.getMetadata(id)?.folderId

            folderId?.takeIf { ServerFolderManager.getFolder(it) != null }
        }

        entries.clear()
        entries.addAll(groupedServers[null].orEmpty())

        for (folder in folders) {
            val folderServers = groupedServers[folder.id].orEmpty()
            entries += FolderListEntry(folder, folderServers.size, refresh)

            if (!folder.collapsed) {
                entries += folderServers
            }
        }
    }
}