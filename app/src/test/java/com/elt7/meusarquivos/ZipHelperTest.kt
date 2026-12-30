package com.elt7.meusarquivos

import com.elt7.meusarquivos.fs.ZipHelper
import com.elt7.meusarquivos.fs.ZipSlipException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import java.io.IOException
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class ZipHelperTest {
    @get:Rule
    val tmp = TemporaryFolder()

    @Test
    fun compressAndExtractRoundTrip() {
        val sourceDir = tmp.newFolder("src")
        val nested = File(sourceDir, "docs").apply { mkdirs() }
        File(nested, "nota.txt").writeText("olá zip")
        File(sourceDir, "raiz.txt").writeText("raiz")

        val zip = File(tmp.root, "out.zip")
        ZipHelper.compress(listOf(sourceDir), zip)
        assertTrue(zip.exists())

        val dest = tmp.newFolder("extract")
        ZipHelper.extract(zip, dest)
        assertEquals("olá zip", File(dest, "src/docs/nota.txt").readText())
        assertEquals("raiz", File(dest, "src/raiz.txt").readText())
    }

    @Test
    fun rejectsZipSlipEntries() {
        val zip = File(tmp.root, "slip.zip")
        ZipOutputStream(FileOutputStream(zip)).use { zos ->
            zos.putNextEntry(ZipEntry("../escape.txt"))
            zos.write("nope".toByteArray())
            zos.closeEntry()
        }
        val dest = tmp.newFolder("safe")
        assertThrows(ZipSlipException::class.java) { ZipHelper.extract(zip, dest) }
        assertTrue(!File(tmp.root, "escape.txt").exists())
        assertTrue(dest.list()!!.isEmpty())
    }

    private fun archive(): File {
        val file = tmp.newFile("data.zip")
        ZipOutputStream(file.outputStream()).use { zip ->
            for (name in listOf("nested/one", "nested/two")) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(ByteArray(5))
                zip.closeEntry()
            }
        }
        return file
    }

    @Test fun rejectsCountSizeAndSpaceAndRemovesNewTrees() {
        val zip = archive()
        val dest = File(tmp.root, "out")
        for (limits in listOf(
            ZipHelper.Limits(entries = 1),
            ZipHelper.Limits(totalBytes = 9),
            ZipHelper.Limits(reserveBytes = Long.MAX_VALUE),
        )) {
            assertThrows(IOException::class.java) { ZipHelper.extract(zip, dest, limits) }
            assertTrue(!dest.exists())
        }
        ZipHelper.extract(zip, dest, ZipHelper.Limits(entries = 2, totalBytes = 10))
        assertEquals(5L, File(dest, "nested/two").length())
    }

    @Test fun rollbackKeepsExistingDirectoryAndNeverOverwrites() {
        val zip = archive()
        val dest = tmp.newFolder("out")
        assertThrows(IOException::class.java) {
            ZipHelper.extract(zip, dest, ZipHelper.Limits(totalBytes = 9))
        }
        assertTrue(dest.list()!!.isEmpty())
        val existing = File(dest, "note").apply { writeText("keep") }
        assertThrows(IllegalArgumentException::class.java) { ZipHelper.extract(zip, dest) }
        assertEquals("keep", existing.readText())
    }
}
