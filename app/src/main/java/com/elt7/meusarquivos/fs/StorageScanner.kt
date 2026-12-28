package com.elt7.meusarquivos.fs

import com.elt7.meusarquivos.model.Category
import com.elt7.meusarquivos.model.FileItem
import java.io.File

object StorageScanner {
    private val skipDirNames = setOf("data", "obb")

    fun listDirectory(directory: File, showHidden: Boolean): List<FileItem> {
        val children = directory.listFiles() ?: return emptyList()
        return children
            .filter { HiddenFiles.accept(it, showHidden) }
            .map { FileItem(it) }
    }

    fun recentFiles(root: File, showHidden: Boolean, limit: Int = 8): List<FileItem> {
        val collected = ArrayList<FileItem>()
        walkFiles(root, showHidden) { file ->
            collected.add(FileItem(file))
        }
        return collected.sortedByDescending { it.modified }.take(limit)
    }

    fun search(root: File, query: String, showHidden: Boolean, limit: Int = 200): List<FileItem> {
        val needle = query.trim().lowercase()
        if (needle.isEmpty()) return emptyList()
        val results = ArrayList<FileItem>()
        walkAll(root, showHidden) { file ->
            if (results.size >= limit) return@walkAll false
            val name = file.name.lowercase()
            val ext = MimeTypes.extensionOf(file.name).orEmpty()
            if (name.contains(needle) || ext.contains(needle.removePrefix("."))) {
                results.add(FileItem(file))
            }
            true
        }
        return results
    }

    fun categoryFiles(root: File, category: Category, showHidden: Boolean, limit: Int = 2000): List<FileItem> {
        if (category == Category.DOWNLOADS) {
            val download = File(root, "Download")
            return if (download.isDirectory) {
                FileSorter.sort(listDirectory(download, showHidden), com.elt7.meusarquivos.model.SortMode.DATE_NEWEST)
            } else {
                emptyList()
            }
        }
        val results = ArrayList<FileItem>()
        walkFiles(root, showHidden) { file ->
            if (results.size >= limit) return@walkFiles
            if (FileClassifier.matches(file.name, category)) {
                results.add(FileItem(file))
            }
        }
        return results
    }

    fun categoryCounts(root: File, showHidden: Boolean): Map<Category, Int> {
        val counts = Category.entries.associateWith { 0 }.toMutableMap()
        val download = File(root, "Download")
        if (download.isDirectory) {
            counts[Category.DOWNLOADS] = listDirectory(download, showHidden).count { !it.isDirectory }
        }
        walkFiles(root, showHidden) { file ->
            when (FileClassifier.categoryOf(file.name)) {
                Category.IMAGES -> counts[Category.IMAGES] = counts.getValue(Category.IMAGES) + 1
                Category.VIDEOS -> counts[Category.VIDEOS] = counts.getValue(Category.VIDEOS) + 1
                Category.AUDIO -> counts[Category.AUDIO] = counts.getValue(Category.AUDIO) + 1
                Category.DOCUMENTS -> counts[Category.DOCUMENTS] = counts.getValue(Category.DOCUMENTS) + 1
                Category.APK -> counts[Category.APK] = counts.getValue(Category.APK) + 1
                Category.ARCHIVES -> counts[Category.ARCHIVES] = counts.getValue(Category.ARCHIVES) + 1
                else -> Unit
            }
        }
        return counts
    }

    private fun walkFiles(root: File, showHidden: Boolean, visitor: (File) -> Unit) {
        walkAll(root, showHidden) { file ->
            if (file.isFile) visitor(file)
            true
        }
    }

    private fun walkAll(root: File, showHidden: Boolean, visitor: (File) -> Boolean): Boolean {
        val stack = ArrayDeque<File>()
        stack.add(root)
        while (stack.isNotEmpty()) {
            val current = stack.removeLast()
            val children = current.listFiles() ?: continue
            for (child in children) {
                if (!HiddenFiles.accept(child, showHidden)) continue
                if (child.isDirectory) {
                    if (shouldSkipDirectory(root, child)) continue
                    if (!visitor(child)) return false
                    stack.add(child)
                } else {
                    if (!visitor(child)) return false
                }
            }
        }
        return true
    }

    private fun shouldSkipDirectory(root: File, directory: File): Boolean {
        val androidDir = File(root, "Android")
        if (directory.parentFile == androidDir && directory.name in skipDirNames) {
            return true
        }
        return false
    }
}
