package com.elt7.meusarquivos.util

import android.os.Environment
import android.os.StatFs
import com.elt7.meusarquivos.model.StorageStats
import java.io.File

object StoragePaths {
    fun internalRoot(): File = Environment.getExternalStorageDirectory()

    fun stats(root: File = internalRoot()): StorageStats {
        return try {
            val stat = StatFs(root.absolutePath)
            StorageStats(
                totalBytes = stat.totalBytes,
                freeBytes = stat.availableBytes,
            )
        } catch (_: Exception) {
            StorageStats(0L, 0L)
        }
    }

    fun displayPath(root: File, current: File, rootLabel: String): List<Pair<String, File>> {
        val crumbs = ArrayList<Pair<String, File>>()
        crumbs.add(rootLabel to root)
        if (current.absolutePath == root.absolutePath) return crumbs
        val relative = current.absolutePath.removePrefix(root.absolutePath).trim('/')
        if (relative.isEmpty()) return crumbs
        var cursor = root
        relative.split('/').filter { it.isNotEmpty() }.forEach { segment ->
            cursor = File(cursor, segment)
            crumbs.add(segment to cursor)
        }
        return crumbs
    }
}
