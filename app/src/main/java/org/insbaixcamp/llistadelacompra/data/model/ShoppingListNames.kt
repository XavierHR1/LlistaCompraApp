package org.insbaixcamp.llistadelacompra.data.model

internal fun Iterable<ShoppingList>.hasDuplicateListName(
    name: String,
    excludingListId: String? = null,
): Boolean {
    val trimmedName = name.trim()
    return any { it.id != excludingListId && it.name.trim().equals(trimmedName, ignoreCase = true) }
}
