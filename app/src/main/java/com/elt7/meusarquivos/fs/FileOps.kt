package com.elt7.meusarquivos.fs

import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardOpenOption.CREATE_NEW

object FileOps {
    private fun prepare(source: File, destination: File) {
        require(source.exists() && !Files.isSymbolicLink(source.toPath()))
        if (source.isDirectory) {
            require(!destination.canonicalFile.toPath().startsWith(source.canonicalFile.toPath())) {
                "A pasta de destino está dentro da origem"
            }
        }
        Files.createDirectories(destination.toPath())
    }

    fun copy(source: File, destinationDir: File): File {
        prepare(source, destinationDir)
        return copyTree(source, destinationDir, null)
    }

    fun move(source: File, destinationDir: File): File {
        prepare(source, destinationDir)
        if (source.parentFile?.canonicalFile == destinationDir.canonicalFile) return source
        val desired = File(destinationDir, source.name)
        if (!desired.exists() && source.renameTo(desired)) return desired

        // Only remove entries actually copied. A late arrival must survive the move.
        val originals = mutableListOf<Original>()
        val copied = copyTree(source, destinationDir, originals)
        originals.forEach { it.removeIfUnchanged() }
        return copied
    }

    private class Original(val file: File) {
        val directory = file.isDirectory
        val size = file.length()
        val modified = file.lastModified()

        fun changed() = Files.isSymbolicLink(file.toPath()) || directory != file.isDirectory ||
            (!directory && (file.length() != size || file.lastModified() != modified))

        fun removeIfUnchanged() {
            if (changed() || !file.delete()) throw IOException("Falha ao remover origem: $file")
        }
    }

    private fun copyTree(source: File, destinationDir: File, originals: MutableList<Original>?): File {
        val target = ConflictNamer.uniqueFile(destinationDir, source.name)
        val created = mutableListOf<File>()
        try {
            fun visit(input: File, output: File) {
                require(!Files.isSymbolicLink(input.toPath()))
                val original = Original(input)
                if (original.directory) {
                    Files.createDirectory(output.toPath())
                    created.add(output)
                    val children = input.listFiles() ?: throw IOException("Falha ao listar $input")
                    children.forEach { visit(it, File(output, it.name)) }
                } else {
                    require(input.isFile)
                    val bytes = Files.newOutputStream(output.toPath(), CREATE_NEW).use { stream ->
                        created.add(output)
                        input.inputStream().use { it.copyTo(stream) }
                    }
                    if (bytes != original.size || output.length() != bytes || original.changed()) {
                        throw IOException("Cópia incompleta ou origem alterada: $input")
                    }
                    output.setLastModified(original.modified)
                }
                originals?.add(original)
            }
            visit(source, target)
            return target
        } catch (error: Exception) {
            cleanup(created, error)
            throw error
        }
    }

    internal fun cleanup(created: List<File>, error: Exception) {
        created.asReversed().forEach { file ->
            try {
                Files.deleteIfExists(file.toPath())
            } catch (failure: Exception) {
                error.addSuppressed(failure)
            }
        }
    }

    fun deleteRecursively(target: File): Boolean = try {
        if (!Files.isSymbolicLink(target.toPath()) && target.isDirectory) {
            val children = target.listFiles() ?: throw IOException("Falha ao listar $target")
            for (child in children) {
                if (!deleteRecursively(child)) throw IOException("Falha ao excluir $child")
            }
        }
        target.delete()
    } catch (_: Exception) {
        false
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
}
