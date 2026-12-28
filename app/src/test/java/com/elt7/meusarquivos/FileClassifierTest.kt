package com.elt7.meusarquivos

import com.elt7.meusarquivos.fs.FileClassifier
import com.elt7.meusarquivos.model.Category
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FileClassifierTest {
    @Test
    fun classifiesImagesVideosAudio() {
        assertEquals(Category.IMAGES, FileClassifier.categoryOf("foto.JPG"))
        assertEquals(Category.VIDEOS, FileClassifier.categoryOf("clip.mp4"))
        assertEquals(Category.AUDIO, FileClassifier.categoryOf("musica.flac"))
    }

    @Test
    fun classifiesDocumentsApkAndZip() {
        assertEquals(Category.DOCUMENTS, FileClassifier.categoryOf("relatorio.pdf"))
        assertEquals(Category.DOCUMENTS, FileClassifier.categoryOf("Main.kt"))
        assertEquals(Category.DOCUMENTS, FileClassifier.categoryOf("planilha.xlsx"))
        assertEquals(Category.APK, FileClassifier.categoryOf("app-release.apk"))
        assertEquals(Category.ARCHIVES, FileClassifier.categoryOf("backup.zip"))
    }

    @Test
    fun ignoresDirectoriesAndUnknownTypes() {
        assertNull(FileClassifier.categoryOf("Download", isDirectory = true))
        assertNull(FileClassifier.categoryOf("arquivo.bin"))
        assertFalse(FileClassifier.matches("pasta", Category.IMAGES, isDirectory = true))
        assertTrue(FileClassifier.matches("nota.txt", Category.DOCUMENTS))
    }
}
