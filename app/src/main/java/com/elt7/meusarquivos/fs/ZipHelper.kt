package com.elt7.meusarquivos.fs

import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardOpenOption.CREATE_NEW
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

class ZipSlipException(message: String) : SecurityException(message)

object ZipHelper {
    fun compress(sources: List<File>, destinationZip: File) {
        destinationZip.parentFile?.mkdirs()
        ZipOutputStream(BufferedOutputStream(FileOutputStream(destinationZip))).use { zos ->
            sources.forEach { source ->
                if (!source.exists()) return@forEach
                val parent = source.parentFile ?: source
                addToZip(zos, source, parent)
            }
        }
    }

    internal data class Limits(
        val entries: Int = 10_000,
        val totalBytes: Long = 2L shl 30,
        val reserveBytes: Long = 64L shl 20,
    )

    internal fun extract(zipFile: File, destinationDir: File, limits: Limits = Limits()) {
        val created = mutableListOf<File>()
        try {
            ZipFile(zipFile).use { zip ->
                if (zip.size() > limits.entries) throw IOException("Muitas entradas no ZIP")
                if (!destinationDir.exists()) {
                    Files.createDirectory(destinationDir.toPath())
                    created.add(destinationDir)
                }
                require(!Files.isSymbolicLink(destinationDir.toPath()) && destinationDir.list()?.isEmpty() == true)
                val root = destinationDir.canonicalFile
                val buffer = ByteArray(64 * 1024)
                var remaining = limits.totalBytes
                var directories = 0
                fun checkBudget(bytes: Long) {
                    if (bytes > remaining) throw IOException("Limite de extração excedido")
                    if (bytes > root.usableSpace - limits.reserveBytes) throw IOException("Espaço insuficiente")
                }
                for (entry in zip.entries()) {
                    val parts = entry.name.removeSuffix("/").split('/')
                    if (parts.size > 64 || parts.any { it.isEmpty() || it == "." || it == ".." }) {
                        throw ZipSlipException("Caminho ZIP inválido")
                    }
                    var parent = root
                    for (part in parts.take(if (entry.isDirectory) parts.size else parts.size - 1)) {
                        parent = File(parent, part)
                        if (!parent.exists()) {
                            if (++directories > limits.entries) throw IOException("Muitas pastas no ZIP")
                            checkBudget(1)
                            Files.createDirectory(parent.toPath())
                            created.add(parent)
                        }
                        require(parent.isDirectory && !Files.isSymbolicLink(parent.toPath()))
                    }
                    if (entry.isDirectory) continue
                    val file = File(parent, parts.last())
                    assertInsideDestination(root, file)
                    checkBudget(entry.size)
                    val crc = CRC32()
                    var written = 0L
                    Files.newOutputStream(file.toPath(), CREATE_NEW).use { output ->
                        created.add(file)
                        zip.getInputStream(entry).use { input ->
                            while (true) {
                                val count = input.read(buffer)
                                if (count < 0) break
                                checkBudget(count.toLong())
                                output.write(buffer, 0, count)
                                crc.update(buffer, 0, count)
                                remaining -= count
                                written += count
                            }
                        }
                    }
                    if (written != entry.size || crc.value != entry.crc) throw IOException("Entrada ZIP incompleta")
                }
            }
        } catch (error: Exception) {
            FileOps.cleanup(created, error)
            throw error
        }
    }

    fun assertInsideDestination(destinationDir: File, candidate: File) {
        val destPath = destinationDir.canonicalFile.path
        val candidatePath = candidate.canonicalFile.path
        val prefix = if (destPath.endsWith(File.separator)) destPath else destPath + File.separator
        if (candidatePath != destPath && !candidatePath.startsWith(prefix)) {
            throw ZipSlipException("Entrada ZIP fora do destino: ${candidate.path}")
        }
    }

    private fun addToZip(zos: ZipOutputStream, file: File, root: File) {
        val relative = file.relativeTo(root).path.replace(File.separatorChar, '/')
        if (file.isDirectory) {
            val dirName = if (relative.endsWith("/")) relative else "$relative/"
            if (dirName != "/") {
                zos.putNextEntry(ZipEntry(dirName))
                zos.closeEntry()
            }
            file.listFiles()?.forEach { child -> addToZip(zos, child, root) }
        } else {
            zos.putNextEntry(ZipEntry(relative.ifEmpty { file.name }))
            FileInputStream(file).use { input -> input.copyTo(zos) }
            zos.closeEntry()
        }
    }
}
