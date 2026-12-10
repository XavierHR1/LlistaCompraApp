package org.insbaixcamp.llistadelacompra.data.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShoppingListNamesTest {
    private val lists = listOf(
        ShoppingList(id = "weekly", name = "  Compra setmanal "),
        ShoppingList(id = "party", name = "Festa"),
    )

    @Test
    fun detectsDuplicateIgnoringCaseAndSurroundingSpaces() {
        assertTrue(lists.hasDuplicateListName(" COMPRA SETMANAL "))
    }

    @Test
    fun acceptsDistinctName() {
        assertFalse(lists.hasDuplicateListName("Compra mensual"))
    }

    @Test
    fun allowsKeepingTheCurrentNameWhileRenaming() {
        assertFalse(lists.hasDuplicateListName("compra setmanal", excludingListId = "weekly"))
    }

    @Test
    fun detectsConflictWithAnotherListWhileRenaming() {
        assertTrue(lists.hasDuplicateListName(" festa ", excludingListId = "weekly"))
    }
}
