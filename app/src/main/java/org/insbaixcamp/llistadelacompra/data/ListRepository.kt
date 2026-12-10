package org.insbaixcamp.llistadelacompra.data

import org.insbaixcamp.llistadelacompra.data.model.Category
import org.insbaixcamp.llistadelacompra.data.model.Member
import org.insbaixcamp.llistadelacompra.data.model.Product
import org.insbaixcamp.llistadelacompra.data.model.ShoppingList
import org.insbaixcamp.llistadelacompra.data.model.hasDuplicateListName
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ListRepository {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()

    private val usersCol = db.collection("users")
    private val listsCol = db.collection("shopping_lists")

    val currentUserId: String get() = auth.currentUser?.uid.orEmpty()
    val currentUserEmail: String get() = auth.currentUser?.email.orEmpty()

    private fun listDoc(listId: String) = listsCol.document(listId)
    private fun categoriesCol(listId: String) = listDoc(listId).collection("categories")
    private fun productsCol(listId: String) = listDoc(listId).collection("products")
    private fun membersCol(listId: String) = listDoc(listId).collection("members")

    // ----------------------------------------------------------------
    // LLISTES
    // ----------------------------------------------------------------

    fun observeList(listId: String): Flow<ShoppingList?> = callbackFlow {
        val registration = listDoc(listId).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            trySend(snapshot?.takeIf { it.exists() }?.toShoppingList())
        }
        awaitClose { registration.remove() }
    }

    fun observeMyLists(): Flow<List<ShoppingList>> = callbackFlow {
        val uid = currentUserId
        if (uid.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val registration = listsCol
            .whereArrayContains("memberIds", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val lists = snapshot?.documents?.map { it.toShoppingList() }.orEmpty()
                trySend(lists.sortedByDescending { it.createdAt })
            }
        awaitClose { registration.remove() }
    }

    suspend fun createList(name: String): String {
        val trimmed = name.trim()
        val uid = currentUserId
        if (uid.isBlank()) error("No s'ha iniciat sessió.")

        val existing = listsCol
            .whereArrayContains("memberIds", uid)
            .get()
            .await()
            .documents
            .map { it.toShoppingList() }

        if (existing.hasDuplicateListName(trimmed)) {
            error("Ja tens una llista anomenada \"$trimmed\". Tria un nom diferent.")
        }

        val email = currentUserEmail
        val ref = listsCol.document()
        val data = mapOf(
            "name" to trimmed,
            "ownerId" to uid,
            "memberIds" to listOf(uid),
            "createdAt" to System.currentTimeMillis(),
        )
        ref.set(data).await()
        membersCol(ref.id).document(uid).set(
            mapOf("email" to email, "role" to "owner", "joinedAt" to System.currentTimeMillis())
        ).await()

        val batch = db.batch()
        AutoCategorizer.defaultCategories.forEachIndexed { index, (catName, emoji) ->
            batch.set(
                categoriesCol(ref.id).document(),
                mapOf("name" to catName, "emoji" to emoji, "order" to index),
            )
        }
        batch.commit().await()
        return ref.id
    }

    suspend fun renameList(listId: String, name: String) {
        val trimmed = name.trim()
        val uid = currentUserId
        if (uid.isBlank()) error("No s'ha iniciat sessió.")

        val existing = listsCol
            .whereArrayContains("memberIds", uid)
            .get()
            .await()
            .documents
            .map { it.toShoppingList() }

        if (existing.hasDuplicateListName(trimmed, excludingListId = listId)) {
            error("Ja tens una llista anomenada \"$trimmed\". Tria un nom diferent.")
        }

        listDoc(listId).update("name", trimmed).await()
    }

    suspend fun deleteList(listId: String) {
        // Firestore no esborra subcol·leccions en cascada: ho fem manualment.
        deleteCollection(productsCol(listId))
        deleteCollection(categoriesCol(listId))
        deleteCollection(membersCol(listId))
        listDoc(listId).delete().await()
    }

    private suspend fun deleteCollection(collection: com.google.firebase.firestore.CollectionReference) {
        val docs = collection.get().await().documents
        if (docs.isEmpty()) return
        val batch = db.batch()
        docs.forEach { batch.delete(it.reference) }
        batch.commit().await()
    }

    // ----------------------------------------------------------------
    // CATEGORIES
    // ----------------------------------------------------------------

    fun observeCategories(listId: String): Flow<List<Category>> = callbackFlow {
        val registration = categoriesCol(listId).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val categories = snapshot?.documents?.map { it.toCategory() }.orEmpty()
            trySend(categories.sortedBy { it.order })
        }
        awaitClose { registration.remove() }
    }

    suspend fun addCategory(listId: String, name: String, emoji: String, order: Int) {
        categoriesCol(listId).add(
            mapOf("name" to name.trim(), "emoji" to emoji, "order" to order)
        ).await()
    }

    suspend fun updateCategory(listId: String, categoryId: String, name: String, emoji: String) {
        categoriesCol(listId).document(categoryId)
            .update(mapOf("name" to name.trim(), "emoji" to emoji)).await()
    }

    suspend fun deleteCategory(listId: String, categoryId: String) {
        // Els productes d'aquesta categoria passen a "sense categoria".
        val affected = productsCol(listId).whereEqualTo("categoryId", categoryId).get().await().documents
        if (affected.isNotEmpty()) {
            val batch = db.batch()
            affected.forEach { batch.update(it.reference, "categoryId", "") }
            batch.commit().await()
        }
        categoriesCol(listId).document(categoryId).delete().await()
    }

    // ----------------------------------------------------------------
    // PRODUCTES
    // ----------------------------------------------------------------

    fun observeProducts(listId: String): Flow<List<Product>> = callbackFlow {
        val registration = productsCol(listId).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val products = snapshot?.documents?.map { it.toProduct() }.orEmpty()
            trySend(products)
        }
        awaitClose { registration.remove() }
    }

    suspend fun addProduct(listId: String, product: Product) {
        productsCol(listId).add(product.toMap()).await()
    }

    suspend fun updateProduct(listId: String, product: Product) {
        productsCol(listId).document(product.id).set(product.toMap(), SetOptions.merge()).await()
    }

    suspend fun setProductCompleted(listId: String, productId: String, completed: Boolean) {
        productsCol(listId).document(productId).update("completed", completed).await()
    }

    suspend fun deleteProduct(listId: String, productId: String) {
        productsCol(listId).document(productId).delete().await()
    }

    // ----------------------------------------------------------------
    // COMPARTICIO
    // ----------------------------------------------------------------

    fun observeMembers(listId: String): Flow<List<Member>> = callbackFlow {
        val registration = membersCol(listId).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val members = snapshot?.documents?.map {
                Member(
                    uid = it.id,
                    email = it.getString("email").orEmpty(),
                    isOwner = it.getString("role") == "owner",
                )
            }.orEmpty()
            trySend(members.sortedWith(compareByDescending<Member> { it.isOwner }.thenBy { it.email }))
        }
        awaitClose { registration.remove() }
    }

    /**
     * Comparteix la llista amb l'usuari que tingui aquest correu.
     * Cal que l'altre usuari s'hagi registrat abans a l'aplicacio.
     */
    suspend fun shareListByEmail(listId: String, email: String): Result<Unit> = runCatching {
        val normalized = email.trim().lowercase()
        if (normalized.isBlank()) error("Introdueix un correu electrònic.")
        if (normalized == currentUserEmail.lowercase()) {
            error("Aquest correu ja és el teu.")
        }
        val snapshot = usersCol.whereEqualTo("email", normalized).limit(1).get().await()
        val userDoc = snapshot.documents.firstOrNull()
            ?: error("No hi ha cap usuari registrat amb aquest correu.")
        val targetUid = userDoc.id

        val current = listDoc(listId).get().await()
        val memberIds = current.get("memberIds") as? List<*> ?: emptyList<Any>()
        if (memberIds.contains(targetUid)) error("Aquest usuari ja té accés a la llista.")

        listDoc(listId).update("memberIds", FieldValue.arrayUnion(targetUid)).await()
        membersCol(listId).document(targetUid).set(
            mapOf("email" to normalized, "role" to "member", "joinedAt" to System.currentTimeMillis())
        ).await()
    }

    suspend fun removeMember(listId: String, memberUid: String) {
        listDoc(listId).update("memberIds", FieldValue.arrayRemove(memberUid)).await()
        membersCol(listId).document(memberUid).delete().await()
    }

    /** Un membre (no propietari) abandona la llista. */
    suspend fun leaveList(listId: String) {
        val uid = currentUserId
        listDoc(listId).update("memberIds", FieldValue.arrayRemove(uid)).await()
        membersCol(listId).document(uid).delete().await()
    }

    // ----------------------------------------------------------------
    // MAPPERS
    // ----------------------------------------------------------------

    private fun DocumentSnapshot.toShoppingList(): ShoppingList = ShoppingList(
        id = id,
        name = getString("name").orEmpty(),
        ownerId = getString("ownerId").orEmpty(),
        memberIds = (get("memberIds") as? List<*>)?.mapNotNull { it as? String }.orEmpty(),
        createdAt = getLong("createdAt") ?: 0L,
    )

    private fun DocumentSnapshot.toCategory(): Category = Category(
        id = id,
        name = getString("name").orEmpty(),
        emoji = getString("emoji") ?: "\uD83D\uDCE6",
        order = (getLong("order") ?: 0L).toInt(),
    )

    private fun DocumentSnapshot.toProduct(): Product = Product(
        id = id,
        name = getString("name").orEmpty(),
        categoryId = getString("categoryId").orEmpty(),
        completed = getBoolean("completed") ?: false,
        tags = (get("tags") as? List<*>)?.mapNotNull { it as? String }.orEmpty(),
        icon = getString("icon").orEmpty(),
        quantity = getString("quantity").orEmpty(),
        createdAt = getLong("createdAt") ?: 0L,
    )

    private fun Product.toMap(): Map<String, Any> = mapOf(
        "name" to name,
        "categoryId" to categoryId,
        "completed" to completed,
        "tags" to tags,
        "icon" to icon,
        "quantity" to quantity,
        "createdAt" to if (createdAt > 0) createdAt else System.currentTimeMillis(),
    )
}
