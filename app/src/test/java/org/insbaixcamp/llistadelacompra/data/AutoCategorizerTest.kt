package org.insbaixcamp.llistadelacompra.data

import org.insbaixcamp.llistadelacompra.data.model.Category
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class AutoCategorizerTest {
    @Test
    fun normalizesCaseAccentsAndSurroundingSpaces() {
        assertEquals("tomaquet i cafe", AutoCategorizer.normalize("  TOMÀQUET i CAFÈ  "))
    }

    @Test
    fun exactMultiwordNameTakesPriorityOverIndividualWords() {
        assertEquals("Congelats", AutoCategorizer.guessCategory("patates congelades"))
    }

    @Test
    fun recognizesProductWordWithinADescription() {
        assertEquals("Làctics", AutoCategorizer.guessCategory("2 × IOGURTS naturals"))
    }

    @Test
    fun recognizesKeywordWithinACompoundName() {
        assertEquals("Neteja i llar", AutoCategorizer.guessCategory("microfregall"))
    }

    @Test
    fun returnsNullForUnknownProduct() {
        assertNull(AutoCategorizer.guessCategory("xyz123"))
    }

    @Test
    fun returnsNullForBlankProductName() {
        assertNull(AutoCategorizer.guessCategory(" \t "))
    }

    @Test
    fun matchesExistingCategoryByNormalizedName() {
        val dairy = Category(id = "dairy", name = "  LACTICS  ")
        val categories = listOf(Category(id = "other", name = "Altres"), dairy)

        assertSame(dairy, AutoCategorizer.guessCategoryIn("llet", categories))
    }

    @Test
    fun returnsNullWhenTheGuessedCategoryDoesNotExistInTheList() {
        val categories = listOf(Category(id = "other", name = "Altres"))

        assertNull(AutoCategorizer.guessCategoryIn("llet", categories))
    }
}
