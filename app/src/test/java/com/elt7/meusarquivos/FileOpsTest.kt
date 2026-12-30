package com.elt7.meusarquivos

import com.elt7.meusarquivos.fs.FileOps
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.IOException

class FileOpsTest {
    @get:Rule val tmp = TemporaryFolder()

    @Test fun rejectsSelfAndDescendantsBeforeCreatingAnything() {
        val src = tmp.newFolder("src")
        for (dest in listOf(src, File(src, "child"), File(src, "../src"))) {
            assertThrows(IllegalArgumentException::class.java) { FileOps.copy(src, dest) }
            assertThrows(IllegalArgumentException::class.java) { FileOps.move(src, dest) }
        }
        assertTrue(src.list()!!.isEmpty())
    }

    @Test fun moveConflictKeepsExistingAndCopiesNestedFiles() {
        val src = tmp.newFolder("src")
        File(src, "note").writeText("ok")
        val dest = tmp.newFolder("src2")
        File(dest, "src").writeText("keep")
        val moved = FileOps.move(src, dest)
        assertEquals("ok", File(moved, "note").readText())
        assertEquals("keep", File(dest, "src").readText())
        assertFalse(src.exists())
        assertTrue(FileOps.deleteRecursively(dest))
        assertFalse(dest.exists())
    }

    @Test fun listingFailurePreservesSourceAndRollsBackCopy() {
        val src = object : File(tmp.newFolder("src").path) {
            override fun listFiles(): Array<File>? = null
            override fun renameTo(dest: File) = false
        }
        File(src, "note").writeText("keep")
        val dest = tmp.newFolder("dest")
        assertThrows(IOException::class.java) { FileOps.move(src, dest) }
        assertTrue(dest.list()!!.isEmpty())
        assertFalse(FileOps.deleteRecursively(src))
        assertEquals("keep", File(src, "note").readText())
    }

    @Test fun failedRemovalReportsFailureAndKeepsVerifiedCopy() {
        val src = object : File(tmp.newFile("note").path) {
            override fun renameTo(dest: File) = false
            override fun delete() = false
        }
        src.writeText("keep")
        val dest = tmp.newFolder("dest")
        assertThrows(IOException::class.java) { FileOps.move(src, dest) }
        assertEquals("keep", File(dest, "note").readText())
        assertEquals("keep", src.readText())
        assertFalse(FileOps.deleteRecursively(src))
    }
}
