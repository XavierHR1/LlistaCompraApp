package org.insbaixcamp.llistadelacompra.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductCatalogTest {
    @Test
    fun searchesByPartialNameIgnoringCaseAndAccents() {
        val names = ProductCatalog.search("  MAQUÉ  ").map { it.name }

        assertEquals(listOf("Tomàquets"), names)
    }

    @Test
    fun returnsWholeCatalogForBlankQuery() {
        assertEquals(ProductCatalog.items, ProductCatalog.search(" \t "))
    }

    @Test
    fun returnsNoResultsForUnknownQuery() {
        assertTrue(ProductCatalog.search("xyz123").isEmpty())
    }

    @Test
    fun filtersProductsByCategory() {
        val names = ProductCatalog.byCategory("Congelats").map { it.name }

        assertEquals(setOf("Pizza", "Croquetes"), names.toSet())
    }

    @Test
    fun returnsNoProductsForUnknownCategory() {
        assertTrue(ProductCatalog.byCategory("Categoria desconeguda").isEmpty())
    }

    @Test
    fun catalogUsesCategoriesCreatedForNewLists() {
        val defaultCategoryNames = AutoCategorizer.defaultCategories.map { it.first }.toSet()
        val unexpectedCategories = ProductCatalog.items.map { it.category }.toSet() - defaultCategoryNames

        assertTrue("Categories desconegudes: $unexpectedCategories", unexpectedCategories.isEmpty())
    }
}
