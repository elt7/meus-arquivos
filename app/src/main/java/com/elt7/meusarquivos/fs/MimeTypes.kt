package com.elt7.meusarquivos.fs

object MimeTypes {
    private val explicit = mapOf(
        "pdf" to "application/pdf",
        "txt" to "text/plain",
        "log" to "text/plain",
        "md" to "text/markdown",
        "xml" to "text/xml",
        "html" to "text/html",
        "htm" to "text/html",
        "json" to "application/json",
        "java" to "text/x-java-source",
        "kt" to "text/x-kotlin",
        "kts" to "text/x-kotlin",
        "gradle" to "text/plain",
        "yaml" to "application/yaml",
        "yml" to "application/yaml",
        "toml" to "application/toml",
        "sh" to "text/x-sh",
        "py" to "text/x-python",
        "js" to "text/javascript",
        "ts" to "text/plain",
        "css" to "text/css",
        "csv" to "text/csv",
        "apk" to "application/vnd.android.package-archive",
        "zip" to "application/zip",
        "jpg" to "image/jpeg",
        "jpeg" to "image/jpeg",
        "png" to "image/png",
        "gif" to "image/gif",
        "webp" to "image/webp",
        "bmp" to "image/bmp",
        "heic" to "image/heic",
        "heif" to "image/heif",
        "mp4" to "video/mp4",
        "mkv" to "video/x-matroska",
        "avi" to "video/x-msvideo",
        "mov" to "video/quicktime",
        "webm" to "video/webm",
        "3gp" to "video/3gpp",
        "mp3" to "audio/mpeg",
        "wav" to "audio/wav",
        "flac" to "audio/flac",
        "aac" to "audio/aac",
        "ogg" to "audio/ogg",
        "m4a" to "audio/mp4",
        "wma" to "audio/x-ms-wma",
        "doc" to "application/msword",
        "docx" to "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "xls" to "application/vnd.ms-excel",
        "xlsx" to "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        "ppt" to "application/vnd.ms-powerpoint",
        "pptx" to "application/vnd.openxmlformats-officedocument.presentationml.presentation",
        "odt" to "application/vnd.oasis.opendocument.text",
        "ods" to "application/vnd.oasis.opendocument.spreadsheet",
        "odp" to "application/vnd.oasis.opendocument.presentation",
        "rtf" to "application/rtf",
    )

    fun extensionOf(name: String?): String? {
        if (name.isNullOrBlank()) return null
        val cleaned = name.substringAfterLast('/').substringAfterLast('\\')
        val dot = cleaned.lastIndexOf('.')
        if (dot <= 0 || dot == cleaned.lastIndex) return null
        return cleaned.substring(dot + 1).lowercase()
    }

    fun mimeForName(name: String?): String {
        val ext = extensionOf(name) ?: return "*/*"
        return explicit[ext] ?: "*/*"
    }

    fun mimeForName(name: String?, fallback: String?): String {
        val mapped = mimeForName(name)
        if (mapped != "*/*") return mapped
        val fb = fallback?.substringBefore(';')?.trim()?.lowercase().orEmpty()
        return fb.ifEmpty { "*/*" }
    }

    fun hasExplicitMapping(name: String?): Boolean {
        val ext = extensionOf(name) ?: return false
        return explicit.containsKey(ext)
    }
}
