package com.thebridge.app.domain.library

import org.junit.Assert.assertEquals
import org.junit.Test

class PsalmProverbCatalogTest {
    @Test
    fun catalog_has12UniqueCategories() {
        val cats = PsalmProverbCatalog.categories
        assertEquals(12, cats.size)
        assertEquals(12, cats.map { it.id }.toSet().size)
    }
}
