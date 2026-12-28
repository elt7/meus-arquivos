package com.elt7.meusarquivos

import com.elt7.meusarquivos.fs.ConflictNamer
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class ConflictNamerTest {
    @get:Rule
    val tmp = TemporaryFolder()

    @Test
    fun keepsOriginalWhenFree() {
        val dir = tmp.newFolder("dest")
        assertEquals("arquivo.txt", ConflictNamer.uniqueName(dir, "arquivo.txt"))
    }

    @Test
    fun appendsIndexOnConflict() {
        val dir = tmp.newFolder("dest")
        File(dir, "arquivo.txt").writeText("a")
        assertEquals("arquivo (1).txt", ConflictNamer.uniqueName(dir, "arquivo.txt"))
        File(dir, "arquivo (1).txt").writeText("b")
        assertEquals("arquivo (2).txt", ConflictNamer.uniqueName(dir, "arquivo.txt"))
    }

    @Test
    fun handlesFoldersWithoutExtension() {
        val dir = tmp.newFolder("dest")
        File(dir, "Fotos").mkdirs()
        assertEquals("Fotos (1)", ConflictNamer.uniqueName(dir, "Fotos"))
    }
}
