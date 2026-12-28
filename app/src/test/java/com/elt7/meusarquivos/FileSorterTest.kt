package com.elt7.meusarquivos

import com.elt7.meusarquivos.fs.FileSorter
import com.elt7.meusarquivos.model.FileItem
import com.elt7.meusarquivos.model.SortMode
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class FileSorterTest {
    private fun item(name: String, dir: Boolean, size: Long, modified: Long) = FileItem(
        file = File("/tmp/$name"),
        name = name,
        path = "/tmp/$name",
        isDirectory = dir,
        size = size,
        modified = modified,
        hidden = name.startsWith("."),
    )

    private val sample = listOf(
        item("zeta.txt", false, 30, 300),
        item("Docs", true, 0, 50),
        item("alpha.txt", false, 10, 100),
        item("Apps", true, 0, 80),
        item("beta.txt", false, 20, 200),
    )

    @Test
    fun foldersComeFirstThenNameAscending() {
        val sorted = FileSorter.sort(sample, SortMode.NAME_ASC)
        assertEquals(listOf("Apps", "Docs", "alpha.txt", "beta.txt", "zeta.txt"), sorted.map { it.name })
    }

    @Test
    fun nameDescendingKeepsFoldersFirst() {
        val sorted = FileSorter.sort(sample, SortMode.NAME_DESC)
        assertEquals(listOf("Docs", "Apps", "zeta.txt", "beta.txt", "alpha.txt"), sorted.map { it.name })
    }

    @Test
    fun dateAndSizeSorts() {
        assertEquals(
            listOf("Apps", "Docs", "zeta.txt", "beta.txt", "alpha.txt"),
            FileSorter.sort(sample, SortMode.DATE_NEWEST).map { it.name },
        )
        assertEquals(
            listOf("Docs", "Apps", "alpha.txt", "beta.txt", "zeta.txt"),
            FileSorter.sort(sample, SortMode.DATE_OLDEST).map { it.name },
        )
        assertEquals(
            listOf("Apps", "Docs", "zeta.txt", "beta.txt", "alpha.txt"),
            FileSorter.sort(sample, SortMode.SIZE_LARGEST).map { it.name },
        )
        assertEquals(
            listOf("Apps", "Docs", "alpha.txt", "beta.txt", "zeta.txt"),
            FileSorter.sort(sample, SortMode.SIZE_SMALLEST).map { it.name },
        )
    }
}
