package org.insbaixcamp.llistadelacompra.data.model

data class ShoppingList(
    val id: String = "",
    val name: String = "",
    val ownerId: String = "",
    val memberIds: List<String> = emptyList(),
    val createdAt: Long = 0L,
)

data class Category(
    val id: String = "",
    val name: String = "",
    val emoji: String = "\uD83D\uDCE6",
    val order: Int = 0,
)

data class Product(
    val id: String = "",
    val name: String = "",
    val categoryId: String = "",
    val completed: Boolean = false,
    val tags: List<String> = emptyList(),
    val icon: String = "",
    val quantity: String = "",
    val createdAt: Long = 0L,
)

data class Member(
    val uid: String = "",
    val email: String = "",
    val isOwner: Boolean = false,
)
