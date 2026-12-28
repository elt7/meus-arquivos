package com.elt7.meusarquivos

import com.elt7.meusarquivos.fs.SizeFormatter
import org.junit.Assert.assertEquals
import org.junit.Test

class SizeFormatterTest {
    @Test
    fun formatsBytesAndUnits() {
        assertEquals("0 B", SizeFormatter.format(0))
        assertEquals("512 B", SizeFormatter.format(512))
        assertEquals("1 KB", SizeFormatter.format(1024))
        assertEquals("1.5 KB", SizeFormatter.format(1536))
        assertEquals("1 MB", SizeFormatter.format(1024L * 1024L))
        assertEquals("1.5 GB", SizeFormatter.formatGb((1.5 * 1024 * 1024 * 1024).toLong()))
    }
}
