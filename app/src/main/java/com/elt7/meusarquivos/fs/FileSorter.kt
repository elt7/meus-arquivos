package com.elt7.meusarquivos.fs

import com.elt7.meusarquivos.model.FileItem
import com.elt7.meusarquivos.model.SortMode

object FileSorter {
    fun sort(items: List<FileItem>, mode: SortMode): List<FileItem> {
        val comparator = comparatorFor(mode)
        val folders = items.filter { it.isDirectory }.sortedWith(comparator)
        val files = items.filter { !it.isDirectory }.sortedWith(comparator)
        return folders + files
    }

    fun comparatorFor(mode: SortMode): Comparator<FileItem> {
        val byName = compareBy<FileItem> { it.name.lowercase() }
        return when (mode) {
            SortMode.NAME_ASC -> byName
            SortMode.NAME_DESC -> byName.reversed()
            SortMode.DATE_NEWEST -> compareByDescending<FileItem> { it.modified }.then(byName)
            SortMode.DATE_OLDEST -> compareBy<FileItem> { it.modified }.then(byName)
            SortMode.SIZE_LARGEST -> compareByDescending<FileItem> { it.size }.then(byName)
            SortMode.SIZE_SMALLEST -> compareBy<FileItem> { it.size }.then(byName)
        }
    }
}
