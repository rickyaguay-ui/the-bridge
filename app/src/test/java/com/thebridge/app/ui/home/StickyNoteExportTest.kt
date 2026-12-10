package com.thebridge.app.ui.home

import org.junit.Assert.assertTrue
import org.junit.Test

class StickyNoteExportTest {
    @Test
    fun formatForShare_includesTagNoteAndFooter() {
        val out = StickyNoteExporter.formatForShare("Praying for peace tomorrow", "Prayer")
        assertTrue(out.contains("[Prayer]"))
        assertTrue(out.contains("Praying for peace tomorrow"))
        assertTrue(out.contains("Shared from The Bridge"))
    }
}
