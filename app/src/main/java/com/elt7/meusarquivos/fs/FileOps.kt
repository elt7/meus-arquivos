package com.elt7.meusarquivos.fs

import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object FileOps {
    fun copy(source: File, destinationDir: File): File {
        require(source.exists()) { "Origem inexistente: ${source.path}" }
        destinationDir.mkdirs()
        val target = ConflictNamer.uniqueFile(destinationDir, source.name)
        if (source.isDirectory) {
            copyDirectory(source, target)
        } else {
            copyFile(source, target)
        }
        return target
    }

    fun move(source: File, destinationDir: File): File {
        require(source.exists()) { "Origem inexistente: ${source.path}" }
        destinationDir.mkdirs()
        val desired = File(destinationDir, source.name)
        if (!desired.exists() && source.renameTo(desired)) {
            return desired
        }
        val copied = copy(source, destinationDir)
        deleteRecursively(source)
        return copied
    }

    fun deleteRecursively(target: File): Boolean {
        if (!target.exists()) return true
        if (target.isDirectory) {
            target.listFiles()?.forEach { child -> deleteRecursively(child) }
        }
        return target.delete()
    }

    fun rename(source: File, newName: String): File {
        val parent = source.parentFile ?: throw IllegalArgumentException("Sem pasta pai")
        val dest = File(parent, newName)
        if (dest.exists()) {
            throw IllegalStateException("Já existe: $newName")
        }
        if (!source.renameTo(dest)) {
            throw IllegalStateException("Falha ao renomear")
        }
        return dest
    }

    fun createFolder(parent: File, name: String): File {
        val folder = ConflictNamer.uniqueFile(parent, name)
        if (!folder.mkdirs() && !folder.isDirectory) {
            throw IllegalStateException("Falha ao criar pasta")
        }
        return folder
    }

    private fun copyDirectory(source: File, target: File) {
        target.mkdirs()
        source.listFiles()?.forEach { child ->
            val destChild = File(target, child.name)
            if (child.isDirectory) {
                copyDirectory(child, destChild)
            } else {
                copyFile(child, destChild)
            }
        }
    }

    private fun copyFile(source: File, target: File) {
        target.parentFile?.mkdirs()
        FileInputStream(source).use { input ->
            FileOutputStream(target).use { output ->
                input.copyTo(output)
            }
        }
        target.setLastModified(source.lastModified())
    }
}
