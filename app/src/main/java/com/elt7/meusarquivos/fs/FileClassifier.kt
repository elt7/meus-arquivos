package com.elt7.meusarquivos.fs

import com.elt7.meusarquivos.model.Category

object FileClassifier {
    private val images = setOf("jpg", "jpeg", "png", "gif", "webp", "bmp", "heic", "heif")
    private val videos = setOf("mp4", "mkv", "avi", "mov", "webm", "3gp", "m4v")
    private val audio = setOf("mp3", "wav", "flac", "aac", "ogg", "m4a", "wma", "opus")
    private val documents = setOf(
        "pdf", "txt", "xml", "html", "htm", "json",
        "java", "kt", "kts", "gradle", "yaml", "yml", "toml",
        "sh", "py", "js", "ts", "css", "csv", "log", "md",
        "doc", "docx", "xls", "xlsx", "ppt", "pptx",
        "odt", "ods", "odp", "rtf", "properties", "ini",
    )

    fun categoryOf(name: String, isDirectory: Boolean = false): Category? {
        if (isDirectory) return null
        val ext = MimeTypes.extensionOf(name) ?: return null
        return when (ext) {
            in images -> Category.IMAGES
            in videos -> Category.VIDEOS
            in audio -> Category.AUDIO
            "apk" -> Category.APK
            "zip" -> Category.ARCHIVES
            in documents -> Category.DOCUMENTS
            else -> null
        }
    }

    fun matches(name: String, category: Category, isDirectory: Boolean = false): Boolean {
        if (category == Category.DOWNLOADS) return !isDirectory
        return categoryOf(name, isDirectory) == category
    }

    fun isImage(name: String) = categoryOf(name) == Category.IMAGES
    fun isVideo(name: String) = categoryOf(name) == Category.VIDEOS
    fun isAudio(name: String) = categoryOf(name) == Category.AUDIO
    fun isDocument(name: String) = categoryOf(name) == Category.DOCUMENTS
    fun isApk(name: String) = categoryOf(name) == Category.APK
    fun isArchive(name: String) = categoryOf(name) == Category.ARCHIVES
}
