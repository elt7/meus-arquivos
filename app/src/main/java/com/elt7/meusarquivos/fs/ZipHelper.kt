package com.elt7.meusarquivos.fs

import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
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

    fun extract(zipFile: File, destinationDir: File) {
        destinationDir.mkdirs()
        val destCanonical = destinationDir.canonicalFile
        ZipInputStream(BufferedInputStream(FileInputStream(zipFile))).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                val outFile = File(destinationDir, entry.name)
                assertInsideDestination(destCanonical, outFile)
                if (entry.isDirectory) {
                    outFile.mkdirs()
                } else {
                    outFile.parentFile?.mkdirs()
                    assertInsideDestination(destCanonical, outFile)
                    FileOutputStream(outFile).use { output ->
                        zis.copyTo(output)
                    }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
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
