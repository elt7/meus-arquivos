package com.elt7.meusarquivos

import com.elt7.meusarquivos.fs.HiddenFiles
import com.elt7.meusarquivos.model.FileItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class HiddenFilesTest {
    @Test
    fun detectsDotPrefix() {
        assertTrue(HiddenFiles.isHidden(".nomedia"))
        assertFalse(HiddenFiles.isHidden("foto.jpg"))
    }

    @Test
    fun filtersWhenHiddenDisabled() {
        val items = listOf(
            FileItem(File("/tmp/.secret"), hidden = true),
            FileItem(File("/tmp/visible.txt"), hidden = false),
        )
        assertEquals(listOf("visible.txt"), HiddenFiles.filter(items, showHidden = false).map { it.name })
        assertEquals(2, HiddenFiles.filter(items, showHidden = true).size)
    }
}
