package com.elt7.meusarquivos.model

import java.io.File

enum class Category {
    IMAGES,
    VIDEOS,
    AUDIO,
    DOCUMENTS,
    DOWNLOADS,
    APK,
    ARCHIVES,
}

enum class SortMode {
    NAME_ASC,
    NAME_DESC,
    DATE_NEWEST,
    DATE_OLDEST,
    SIZE_LARGEST,
    SIZE_SMALLEST,
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

enum class ClipboardMode {
    COPY,
    MOVE,
}

data class FileItem(
    val file: File,
    val name: String = file.name,
    val path: String = file.absolutePath,
    val isDirectory: Boolean = file.isDirectory,
    val size: Long = if (file.isDirectory) 0L else file.length(),
    val modified: Long = file.lastModified(),
    val hidden: Boolean = file.name.startsWith("."),
)

data class CategoryCount(
    val category: Category,
    val count: Int,
)

data class StorageStats(
    val totalBytes: Long,
    val freeBytes: Long,
) {
    val usedBytes: Long get() = (totalBytes - freeBytes).coerceAtLeast(0L)
    val usedRatio: Float
        get() = if (totalBytes <= 0L) 0f else usedBytes.toFloat() / totalBytes.toFloat()
}

data class ClipboardState(
    val mode: ClipboardMode,
    val paths: List<String>,
)
