package com.thebridge.app.domain.plan

import org.junit.Assert.assertEquals
import org.junit.Test

class FollowerPlanCatalogTest {
    @Test
    fun catalog_hasExactly30OrderedMorningsWithUniqueKeys() {
        val entries = FollowerPlanCatalog.entries
        assertEquals(30, entries.size)
        assertEquals((1..30).toList(), entries.map { it.dayNumber })
        assertEquals(30, entries.map { it.contentKey }.toSet().size)
    }
}
