package com.elt7.meusarquivos.fs

import com.elt7.meusarquivos.model.FileItem
import java.io.File

object HiddenFiles {
    fun isHidden(name: String): Boolean = name.startsWith(".")

    fun isHidden(file: File): Boolean = isHidden(file.name)

    fun filter(items: List<FileItem>, showHidden: Boolean): List<FileItem> {
        if (showHidden) return items
        return items.filter { !it.hidden && !isHidden(it.name) }
    }

    fun accept(file: File, showHidden: Boolean): Boolean {
        return showHidden || !isHidden(file)
    }
}
