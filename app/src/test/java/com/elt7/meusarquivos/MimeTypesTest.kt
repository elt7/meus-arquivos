package com.elt7.meusarquivos

import com.elt7.meusarquivos.fs.MimeTypes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MimeTypesTest {
    @Test
    fun mapsRequiredExtensions() {
        assertEquals("application/pdf", MimeTypes.mimeForName("a.pdf"))
        assertEquals("text/plain", MimeTypes.mimeForName("notes.txt"))
        assertEquals("text/plain", MimeTypes.mimeForName("app.log"))
        assertEquals("text/markdown", MimeTypes.mimeForName("README.md"))
        assertEquals("text/xml", MimeTypes.mimeForName("AndroidManifest.xml"))
        assertEquals("text/html", MimeTypes.mimeForName("index.html"))
        assertEquals("text/html", MimeTypes.mimeForName("page.htm"))
        assertEquals("application/json", MimeTypes.mimeForName("data.json"))
        assertEquals("text/x-java-source", MimeTypes.mimeForName("Main.java"))
        assertEquals("text/x-kotlin", MimeTypes.mimeForName("Main.kt"))
        assertEquals("text/x-kotlin", MimeTypes.mimeForName("build.gradle.kts"))
        assertEquals("text/plain", MimeTypes.mimeForName("build.gradle"))
        assertEquals("application/yaml", MimeTypes.mimeForName("config.yaml"))
        assertEquals("application/yaml", MimeTypes.mimeForName("config.yml"))
        assertEquals("application/toml", MimeTypes.mimeForName("Cargo.toml"))
        assertEquals("text/x-sh", MimeTypes.mimeForName("run.sh"))
        assertEquals("text/x-python", MimeTypes.mimeForName("main.py"))
        assertEquals("text/javascript", MimeTypes.mimeForName("app.js"))
        assertEquals("text/plain", MimeTypes.mimeForName("app.ts"))
        assertEquals("text/css", MimeTypes.mimeForName("style.css"))
        assertEquals("text/csv", MimeTypes.mimeForName("table.csv"))
        assertEquals("application/vnd.android.package-archive", MimeTypes.mimeForName("app.apk"))
        assertEquals("application/zip", MimeTypes.mimeForName("files.zip"))
    }

    @Test
    fun unknownFallsBack() {
        assertEquals("*/*", MimeTypes.mimeForName("file.bin"))
        assertEquals("image/png", MimeTypes.mimeForName("x.bin", "image/png"))
        assertTrue(MimeTypes.hasExplicitMapping("doc.pdf"))
    }
}
