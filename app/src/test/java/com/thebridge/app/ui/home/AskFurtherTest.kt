package com.thebridge.app.ui.home

import org.junit.Assert.assertTrue
import org.junit.Test

class AskFurtherTest {
    @Test
    fun format_includesScriptureCategoryAndContext() {
        val text = AskFurtherTemplate.format(
            scriptureRef = "Psalm 23:1-3",
            category = "Stillness",
            sittingWith = "Finding peace before a busy day.",
        )

        assertTrue(text.contains("Scripture: Psalm 23:1-3"))
        assertTrue(text.contains("Category: Stillness"))
        assertTrue(text.contains("Finding peace before a busy day."))
        assertTrue(text.contains("Carried from The Bridge"))
    }

    @Test
    fun format_providesSafeDefaultsWhenFieldsAreBlank() {
        val text = AskFurtherTemplate.format(" ", " ", " ")
        assertTrue(text.contains("Scripture: None selected"))
        assertTrue(text.contains("Category: General Reflection"))
        assertTrue(text.contains("Seeking clarity and peace today."))
    }
}
