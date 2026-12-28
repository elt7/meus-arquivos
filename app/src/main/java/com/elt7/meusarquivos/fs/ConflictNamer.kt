package com.elt7.meusarquivos.fs

import java.io.File

object ConflictNamer {
    fun uniqueName(directory: File, desiredName: String): String {
        if (!File(directory, desiredName).exists()) return desiredName
        val (base, ext) = splitName(desiredName)
        var index = 1
        while (true) {
            val candidate = "$base ($index)$ext"
            if (!File(directory, candidate).exists()) return candidate
            index++
        }
    }

    fun uniqueFile(directory: File, desiredName: String): File {
        return File(directory, uniqueName(directory, desiredName))
    }

    fun splitName(name: String): Pair<String, String> {
        val dot = name.lastIndexOf('.')
        if (dot <= 0 || dot == name.lastIndex) {
            return name to ""
        }
        return name.substring(0, dot) to name.substring(dot)
    }
}
