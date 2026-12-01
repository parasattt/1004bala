package com.example.a1004bala.ui.screens.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupMessageTextTest {

    @Test
    fun exported_showsBookCount() {
        assertTrue(BackupMessage.Exported(7).toText().contains("7"))
    }

    @Test
    fun imported_showsBookCount() {
        assertTrue(BackupMessage.Imported(12).toText().contains("12"))
    }

    @Test
    fun exported_withZeroBooks_stillShowsCount() {
        assertTrue(BackupMessage.Exported(0).toText().contains("0"))
    }

    @Test
    fun failureMessages_areDistinct() {
        val texts = listOf(
            BackupMessage.ExportFailed.toText(),
            BackupMessage.ImportFailed.toText(),
            BackupMessage.InvalidFile.toText()
        )
        assertEquals(texts.size, texts.toSet().size)
    }

    @Test
    fun successAndFailure_differ() {
        assertNotEquals(
            BackupMessage.Exported(1).toText(),
            BackupMessage.ExportFailed.toText()
        )
    }
}
