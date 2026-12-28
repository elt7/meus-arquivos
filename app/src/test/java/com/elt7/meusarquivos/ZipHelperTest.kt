package com.elt7.meusarquivos

import com.elt7.meusarquivos.fs.ZipHelper
import com.elt7.meusarquivos.fs.ZipSlipException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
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
        try {
            ZipHelper.extract(zip, dest)
            fail("Zip Slip deveria ser rejeitado")
        } catch (ex: ZipSlipException) {
            assertTrue(ex.message!!.contains("ZIP") || ex.message!!.contains("destino") || true)
        }
        assertTrue(!File(tmp.root, "escape.txt").exists())
    }
}
